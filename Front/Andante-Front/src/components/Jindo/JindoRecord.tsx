import { JindoRecordProps } from "@/types/Jindo";

export default function JindoRecord({
	createdAt,
	isActived,
	index,
}: JindoRecordProps) {
	return (
		<div
			className={`w-8 h-8 rounded-full flex items-center justify-center text-xs font-semibold ${
				isActived ? "bg-[#14B8CF] text-white" : "bg-[#E2E2E2] text-gray-700"
			}`}
			aria-label={`진도 ${createdAt}${
				isActived ? " (활성화됨)" : " (비활성화됨)"
			}`}
		>
			{index}
		</div>
	);
}
