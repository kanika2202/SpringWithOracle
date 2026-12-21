
document.addEventListener("DOMContentLoaded", function () {

    const registerForm = document.getElementById("registerForm");
    const registerBtn = document.getElementById("registerBtn");
    const message = document.getElementById("message");

    registerForm.addEventListener("submit", async function (event) {

        event.preventDefault();

        // Get form values
        const fullName = document.getElementById("fullName").value.trim();
        const username = document.getElementById("username").value.trim();
        const email = document.getElementById("email").value.trim();
        const password = document.getElementById("password").value;
        const confirmPassword = document.getElementById("confirmPassword").value;
        const bio = document.getElementById("bio").value.trim();

        // Validate
        if (!fullName || !username || !email || !password) {
            showMessage("Please fill in all required fields.", "red");
            return;
        }

        if (password.length < 8) {
            showMessage("Password must be at least 8 characters.", "red");
            return;
        }

        if (password !== confirmPassword) {
            showMessage("Passwords do not match!", "red");
            return;
        }

        // Loading
        registerBtn.disabled = true;
        registerBtn.textContent = "Creating Account...";
        showMessage("", "");

        try {

            // Send POST request
            const response = await fetch("/api/users", {
                method: "POST",

                headers: {
                    "Content-Type": "application/json"
                },

                body: JSON.stringify({

                    fullName: fullName,
                    username: username,
                    email: email,
                    password: password,
                    bio: bio

                })
            });

            // Read response
            const result = await response.json().catch(() => ({}));

            if (!response.ok) {
                throw new Error(
                    result.message || `Registration failed (${response.status})`
                );
            }

            // Success
            showMessage(
                "Account created successfully! Redirecting to login...",
                "green"
            );

            registerForm.reset();

            setTimeout(() => {
                window.location.href = "/login";
            }, 1500);

        } catch (error) {

            console.error("Registration Error:", error);

            showMessage(
                error.message || "Something went wrong. Please try again.",
                "red"
            );

        } finally {

            registerBtn.disabled = false;
            registerBtn.textContent = "Sign Up";

        }

    });

    // Display message
    function showMessage(text, color) {

        message.textContent = text;
        message.style.color = color;

    }

});
