import MyTabButton from "./MyTabButton";

export default function MyRecordButton() {
	return (
		<section className="gap-2 flex flex-row justify-center">
			<MyTabButton
				name="진도 카드"
				isActive
				onClick={() => alert("진도 카드")}
			/>
			<MyTabButton name="뱃지" isActive={false} onClick={() => alert("뱃지")} />
		</section>
	);
}
