
const registerForm = document.getElementById("registerForm");

registerForm.addEventListener("submit", async function (event) {

    // Prevent page refresh
    event.preventDefault();

    // Get values from inputs
    const fullName = document.getElementById("fullName").value.trim();
    const username = document.getElementById("username").value.trim();
    const email = document.getElementById("email").value.trim();
    const password = document.getElementById("password").value;
    const confirmPassword = document.getElementById("confirmPassword").value;
    const bio = document.getElementById("bio").value.trim();

    const message = document.getElementById("message");
    const registerBtn = document.getElementById("registerBtn");

    // Check password
    if (password !== confirmPassword) {
        message.style.color = "#ff4d4d";
        message.textContent = "Passwords do not match!";
        return;
    }

    if (password.length < 8) {
        message.style.color = "#ff4d4d";
        message.textContent = "Password must be at least 8 characters!";
        return;
    }

    // Prepare user data
    const userData = {
        fullName: fullName,
        username: username,
        email: email,
        password: password,
        bio: bio
    };

    try {

        registerBtn.disabled = true;
        registerBtn.textContent = "Creating account...";

        // Send data to Spring Boot API
        const response = await fetch("/api/users", {
            method: "POST",

            headers: {
                "Content-Type": "application/json"
            },

            body: JSON.stringify(userData)
        });

        const result = await response.json().catch(() => null);

        if (!response.ok) {
            throw new Error(
                result?.message || result?.error || "Registration failed!"
            );
        }

        message.style.color = "#00d084";
        message.textContent = "Account created successfully!";

        registerForm.reset();

    } catch (error) {

        message.style.color = "#ff4d4d";
        message.textContent = error.message;

    } finally {

        registerBtn.disabled = false;
        registerBtn.textContent = "Sign Up";

    }

});
