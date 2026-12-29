export default function convertRuntime(seconds: number): string {
	if (seconds < 60) {
		return `${seconds}초`;
	}
	const minutes = Math.floor(seconds / 60);
	const remainingSeconds = seconds % 60;
	return `${minutes}분 ${remainingSeconds}초`;
}
