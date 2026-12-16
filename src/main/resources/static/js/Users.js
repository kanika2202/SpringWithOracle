
const API = "/api/users";

const userForm = document.getElementById("userForm");
const usersList = document.getElementById("usersList");
const message = document.getElementById("message");

const userId = document.getElementById("userId");
const username = document.getElementById("username");
const email = document.getElementById("email");
const password = document.getElementById("password");
const fullName = document.getElementById("fullName");
const bio = document.getElementById("bio");

const submitBtn = document.getElementById("submitBtn");
const cancelBtn = document.getElementById("cancelBtn");


// GET ALL USERS
async function loadUsers() {

    try {
        const response = await fetch(API);

        if (!response.ok) {
            throw new Error("Cannot load users");
        }

        const users = await response.json();

        usersList.innerHTML = "";

        users.forEach(user => {

            const card = document.createElement("div");
            card.className = "user-card";

            const title = document.createElement("h3");
            title.textContent = user.username;

            const emailText = document.createElement("p");
            emailText.textContent = user.email;

            const nameText = document.createElement("p");
            nameText.textContent = user.fullName || "";

            const bioText = document.createElement("p");
            bioText.textContent = user.bio || "";

            const actions = document.createElement("div");
            actions.className = "actions";

            const editBtn = document.createElement("button");
            editBtn.textContent = "Edit";
            editBtn.className = "edit-btn";
            editBtn.onclick = () => editUser(user);

            const deleteBtn = document.createElement("button");
            deleteBtn.textContent = "Delete";
            deleteBtn.className = "delete-btn";
            deleteBtn.onclick = () => deleteUser(user.userId);

            actions.append(editBtn, deleteBtn);
            card.append(title, emailText, nameText, bioText, actions);

            usersList.appendChild(card);
        });

    } catch (error) {
        message.textContent = error.message;
    }
}


// CREATE AND UPDATE USER
userForm.addEventListener("submit", async (e) => {

    e.preventDefault();

    const id = userId.value;

    const data = {
        username: username.value,
        email: email.value,
        password: password.value,
        fullName: fullName.value,
        bio: bio.value
    };

    try {

        const response = await fetch(
            id ? `${API}/${id}` : API,
            {
                method: id ? "PUT" : "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify(data)
            }
        );

        if (!response.ok) {
            const error = await response.text();
            throw new Error(error || "Operation failed");
        }

        message.textContent = id
            ? "User updated successfully!"
            : "User created successfully!";

        resetForm();
        await loadUsers();

    } catch (error) {
        message.textContent = error.message;
    }
});


// EDIT USER
function editUser(user) {

    userId.value = user.userId;
    username.value = user.username;
    email.value = user.email;
    fullName.value = user.fullName || "";
    bio.value = user.bio || "";

    // Password is optional when updating
    password.required = false;
    password.placeholder = "New Password (leave empty to keep current)";

    submitBtn.textContent = "Update User";
    document.getElementById("formTitle").textContent = "Edit User";

    cancelBtn.hidden = false;

    window.scrollTo({
        top: 0,
        behavior: "smooth"
    });
}


// DELETE USER
async function deleteUser(id) {

    if (!confirm("Are you sure you want to delete this user?")) {
        return;
    }

    try {

        const response = await fetch(`${API}/${id}`, {
            method: "DELETE"
        });

        if (!response.ok) {
            throw new Error("Delete failed");
        }

        message.textContent = "User deleted successfully!";

        await loadUsers();

    } catch (error) {
        message.textContent = error.message;
    }
}


// RESET FORM
function resetForm() {

    userForm.reset();

    userId.value = "";

    password.required = true;
    password.placeholder = "Password";

    submitBtn.textContent = "Create User";

    document.getElementById("formTitle").textContent =
        "Create New User";

    cancelBtn.hidden = true;
}

cancelBtn.addEventListener("click", resetForm);


// LOAD USERS WHEN PAGE OPENS
loadUsers();
