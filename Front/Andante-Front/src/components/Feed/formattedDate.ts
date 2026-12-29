export default function formattedDate(dateString: string) {
	const dateObj = new Date(dateString);
	const month = dateObj.getMonth() + 1;
	const day = dateObj.getDate();
	return `${month}월 ${day}일`;
}
