const copyBtn = document.getElementById("copy-btn");

if (copyBtn) {
    copyBtn.addEventListener("click", async () => {
        const targetId = copyBtn.dataset.copyTarget;
        const target = document.getElementById(targetId);
        if (!target) {
            return;
        }

        try {
            await navigator.clipboard.writeText(target.textContent.trim());
            const previousText = copyBtn.textContent;
            copyBtn.textContent = "Copied";
            setTimeout(() => {
                copyBtn.textContent = previousText;
            }, 1200);
        } catch (error) {
            console.error("Failed to copy text", error);
        }
    });
}
