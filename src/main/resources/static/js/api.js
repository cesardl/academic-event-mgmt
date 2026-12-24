/** Returns true when the application and its database respond. */
export async function isServiceUp() {
    try {
        const response = await fetch('/actuator/health');
        return response.ok;
    } catch {
        return false;
    }
}
