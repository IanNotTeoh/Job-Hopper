function togglePasswords() {
    const ids = ["oldPassword", "newPassword", "retypeNewPassword", "password", "rePassword", "re-password", "new-password"];
    ids.forEach(id => {
        const el = document.getElementById(id);
        if (el) {
            el.type = el.type === "password" ? "text" : "password";
        }
    });
}
