
// ================= LOGIN =================

const loginForm = document.getElementById("loginForm");

if (loginForm) {
    loginForm.addEventListener("submit", async function (event) {
        event.preventDefault();

        const email = document.getElementById("email").value.trim();
        const password = document.getElementById("password").value;
        const rememberMe = document.getElementById("rememberMe").checked;
        const loginButton = document.querySelector(".login-submit");

        if (!email || !password) {
            alert("Please enter email and password.");
            return;
        }

        loginButton.disabled = true;
        loginButton.textContent = "Logging in...";

        try {
            const response = await fetch("/api/users/login", {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify({ email, password })
            });

            const responseText = await response.text();

            let data;
            try {
                data = JSON.parse(responseText);
            } catch {
                data = responseText;
            }

            if (!response.ok) {
                throw new Error(
                    typeof data === "string"
                        ? data
                        : "Invalid email or password."
                );
            }

            if (!data.token || !data.userId) {
                throw new Error("Invalid login response from server.");
            }

            const storage = rememberMe ? localStorage : sessionStorage;

            storage.setItem("token", data.token);
            storage.setItem("tokenType", data.tokenType || "Bearer");
            storage.setItem("userId", data.userId);
            storage.setItem("name", data.name || "");
            storage.setItem("email", data.email || "");

            alert("Login successful! Welcome " + data.name);
            window.location.href = "dashboard.html";

        } catch (error) {
            alert(error.message || "Something went wrong.");
        } finally {
            loginButton.disabled = false;
            loginButton.textContent = "Login to Learneo →";
        }
    });
}


// ================= REGISTRATION =================

const registerForm = document.getElementById("registerForm");

if (registerForm) {
    registerForm.addEventListener("submit", async function (event) {
        event.preventDefault();

        const name = document.getElementById("name").value.trim();
        const email = document.getElementById("email").value.trim();
        const phone = document.getElementById("phone").value.trim();
        const password = document.getElementById("password").value;
        const confirmPassword =
            document.getElementById("confirmPassword").value;

        const registerButton =
            document.querySelector(".register-submit");

        if (!name || !email || !password || !confirmPassword) {
            alert("Please fill all required fields.");
            return;
        }

        if (password.length < 8) {
            alert("Password must contain at least 8 characters.");
            return;
        }

        if (password !== confirmPassword) {
            alert("Passwords do not match!");
            return;
        }

        registerButton.disabled = true;
        registerButton.textContent = "Creating Account...";

        try {
            const response = await fetch("/api/users/register", {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify({
                    name,
                    email,
                    password,
                    phone
                })
            });

            const responseText = await response.text();

            let data;
            try {
                data = JSON.parse(responseText);
            } catch {
                data = responseText;
            }

            if (!response.ok) {
                throw new Error(
                    typeof data === "string"
                        ? data
                        : "Registration failed. Please try again."
                );
            }

            alert("Registration successful! Please login.");
            window.location.href = "login.html";

        } catch (error) {
            alert(error.message || "Something went wrong.");
        } finally {
            registerButton.disabled = false;
            registerButton.textContent = "Create My Account →";
        }
    });
}


// ================= DASHBOARD SESSION =================

const dashboardPage = document.getElementById("dashboardPage");

if (dashboardPage) {

    const token = localStorage.getItem("token")
        || sessionStorage.getItem("token");

    const userId = localStorage.getItem("userId")
        || sessionStorage.getItem("userId");

    let currentToken = token;

    if (!token || !userId) {

        window.location.replace("login.html");

    } else {

        const savedName = localStorage.getItem("name")
            || sessionStorage.getItem("name")
            || "Learner";

        const savedEmail = localStorage.getItem("email")
            || sessionStorage.getItem("email")
            || "";

        function updateNameDisplay(name) {
            const initial = name.charAt(0).toUpperCase();

            const elements = {
                welcomeName: name,
                navUserName: name,
                avatarInitial: initial,
                profileAvatar: initial,
                personalName: name,
                personalFullName: name
            };

            Object.entries(elements).forEach(([id, value]) => {
                const element = document.getElementById(id);
                if (element) {
                    element.textContent = value;
                }
            });
        }

        updateNameDisplay(savedName);

        const personalEmail = document.getElementById("personalEmail");
        const personalEmailDetail =
            document.getElementById("personalEmailDetail");
        const personalId = document.getElementById("personalId");

        if (personalEmail) personalEmail.textContent = savedEmail;
        if (personalEmailDetail) {
            personalEmailDetail.textContent = savedEmail;
        }
        if (personalId) personalId.textContent = userId;


        // ================= LOAD PROFILE =================

        async function loadProfile() {
            try {
                const response = await fetch(
                    "/api/users/profile/" + userId,
                    {
                        method: "GET",
                        headers: {
                            "Authorization": "Bearer " + currentToken
                        }
                    }
                );

                if (!response.ok) {
                    throw new Error("Unable to load profile.");
                }

                const user = await response.json();

                updateNameDisplay(user.name || "Learner");

                const emailElement =
                    document.getElementById("personalEmail");
                const emailDetail =
                    document.getElementById("personalEmailDetail");
                const phoneElement =
                    document.getElementById("personalPhone");
                const bioElement =
                    document.getElementById("personalBio");

                if (emailElement) {
                    emailElement.textContent = user.email || "";
                }

                if (emailDetail) {
                    emailDetail.textContent = user.email || "";
                }

                if (phoneElement) {
                    phoneElement.textContent = user.phone || "Not added";
                }

                if (bioElement) {
                    bioElement.textContent = user.bio || "Not added";
                }

                if (user.profilePhoto) {
                    const avatar =
                        document.getElementById("profileAvatar");

                    if (avatar) {
                        avatar.textContent = "";
                        avatar.style.backgroundImage =
                            "url('" + user.profilePhoto + "')";
                        avatar.style.backgroundSize = "cover";
                        avatar.style.backgroundPosition = "center";
                    }
                }

                const storage = localStorage.getItem("token")
                    ? localStorage
                    : sessionStorage;

                storage.setItem("name", user.name || "Learner");
                storage.setItem("email", user.email || "");

            } catch (error) {
                console.error("Profile loading error:", error);
            }
        }

        loadProfile();


        // ================= NAVIGATION =================

        const navItems = document.querySelectorAll(".nav-item");

        function showPage(page) {

            document.querySelectorAll(".page").forEach(section => {
                section.classList.remove("active");
            });

            navItems.forEach(item => {
                item.classList.remove("active");
            });

            if (page === "profile") {

                const profileSection =
                    document.getElementById("profilePage");

                if (profileSection) {
                    profileSection.classList.add("active");
                }

                const title = document.getElementById("pageTitle");
                const subtitle = document.getElementById("pageSubtitle");

                if (title) title.textContent = "My Profile";

                if (subtitle) {
                    subtitle.textContent =
                        "Your personal account information";
                }

            } else {

                const dashboardSection =
                    document.getElementById("dashboardPage");

                if (dashboardSection) {
                    dashboardSection.classList.add("active");
                }

                const title = document.getElementById("pageTitle");
                const subtitle = document.getElementById("pageSubtitle");

                if (title) title.textContent = "Dashboard";

                if (subtitle) {
                    subtitle.textContent =
                        "Your personal learning workspace";
                }
            }
        }

        // Only buttons having data-page are handled here.
        // My Learning and Explore Skills links navigate normally.

        document.querySelectorAll(".nav-item[data-page]").forEach(item => {

            item.addEventListener("click", function () {
                showPage(this.dataset.page);
                this.classList.add("active");
            });

        });


        // ================= EDIT PROFILE =================

        const editProfileForm =
            document.getElementById("editProfileForm");

        window.openEditProfile = function () {

            document.getElementById("editName").value =
                document.getElementById("personalFullName").textContent;

            const phone =
                document.getElementById("personalPhone").textContent;

            const bio =
                document.getElementById("personalBio").textContent;

            document.getElementById("editPhone").value =
                phone === "Not added" ? "" : phone;

            document.getElementById("editBio").value =
                bio === "Not added" ? "" : bio;

            document.getElementById("editProfileModal")
                .classList.add("show");
        };


        window.closeEditProfile = function () {
            document.getElementById("editProfileModal")
                .classList.remove("show");
        };


        if (editProfileForm) {

            editProfileForm.addEventListener(
                "submit",
                async function (event) {

                    event.preventDefault();

                    const updatedName =
                        document.getElementById("editName").value.trim();

                    const updatedPhone =
                        document.getElementById("editPhone").value.trim();

                    const updatedBio =
                        document.getElementById("editBio").value.trim();

                    const saveButton =
                        document.getElementById("saveProfileBtn");

                    if (!updatedName) {
                        alert("Please enter your name.");
                        return;
                    }

                    saveButton.disabled = true;
                    saveButton.textContent = "Saving...";

                    try {

                        const response = await fetch(
                            "/api/users/profile/" + userId,
                            {
                                method: "PUT",
                                headers: {
                                    "Content-Type": "application/json",
                                    "Authorization": "Bearer " + currentToken
                                },
                                body: JSON.stringify({
                                    name: updatedName,
                                    phone: updatedPhone,
                                    bio: updatedBio
                                })
                            }
                        );

                        const responseText = await response.text();

                        let data;

                        try {
                            data = JSON.parse(responseText);
                        } catch {
                            data = responseText;
                        }

                        if (!response.ok) {
                            throw new Error(
                                typeof data === "string"
                                    ? data
                                    : "Unable to update profile."
                            );
                        }

                        updateNameDisplay(data.name || updatedName);

                        const emailElement =
                            document.getElementById("personalEmail");

                        const emailDetail =
                            document.getElementById("personalEmailDetail");

                        const phoneElement =
                            document.getElementById("personalPhone");

                        const bioElement =
                            document.getElementById("personalBio");

                        if (emailElement) {
                            emailElement.textContent =
                                data.email || savedEmail;
                        }

                        if (emailDetail) {
                            emailDetail.textContent =
                                data.email || savedEmail;
                        }

                        if (phoneElement) {
                            phoneElement.textContent =
                                data.phone || "Not added";
                        }

                        if (bioElement) {
                            bioElement.textContent =
                                data.bio || "Not added";
                        }

                        const storage = localStorage.getItem("token")
                            ? localStorage
                            : sessionStorage;

                        storage.setItem("name", data.name || updatedName);

                        closeEditProfile();

                        alert("Profile updated successfully!");

                    } catch (error) {
                        alert(error.message || "Something went wrong.");
                    } finally {
                        saveButton.disabled = false;
                        saveButton.textContent = "Save Changes";
                    }
                }
            );
        }


        // ================= LOGOUT =================

        window.logout = function () {

            ["token", "tokenType", "userId", "name", "email"].forEach(key => {
                localStorage.removeItem(key);
                sessionStorage.removeItem(key);
            });

            window.location.replace("login.html");
        };

    }
}
// ================= MY LEARNING NAVIGATION =================

document.addEventListener("DOMContentLoaded", function () {

    const myLearningLink = document.getElementById("myLearningLink");

    if (myLearningLink) {
        myLearningLink.addEventListener("click", function (event) {
            event.stopPropagation();
            window.location.assign("/my-learning.html");
        });
    }

});