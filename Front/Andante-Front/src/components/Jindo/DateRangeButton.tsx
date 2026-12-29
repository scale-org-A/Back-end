import { DateRangeButtonProps } from "@/types/Jindo";

export default function DateRangeButton({
	dateRange,
	onClick,
	isActive,
}: DateRangeButtonProps) {
	return (
		<button
			type="button"
			onClick={onClick}
			className={`${
				isActive
					? "bg-black text-white dark:bg-[#0288a6]"
					: "text-black bg-white  border border-[#e0e0e0] dark:bg-gray-300"
			} rounded-3xl py-2 px-2  shadow-custom font-semibold text-xs w-full`}
		>
			{dateRange}
		</button>
	);
}
