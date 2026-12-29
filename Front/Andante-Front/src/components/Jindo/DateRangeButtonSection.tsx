import DateRangeButton from "./DateRangeButton";
import { DateRangeButtonSectionProps } from "@/types/Jindo";

export default function DateRangeButtonSection({
	setStartDate,
	setEndDate,
	activeDateRange,
	setActiveDateRange,
}: DateRangeButtonSectionProps) {
	const calculateDateRange = (dateRange: string) => {
		const today = new Date();
		let start = new Date(today);

		switch (dateRange) {
			case "1주":
				start.setDate(today.getDate() - 7);
				break;
			case "1개월":
				start.setMonth(today.getMonth() - 1);
				break;
			case "3개월":
				start.setMonth(today.getMonth() - 3);
				break;
			case "6개월":
				start.setMonth(today.getMonth() - 6);
				break;
			case "1년":
				start.setFullYear(today.getFullYear() - 1);
				break;
			default:
				start = new Date(today);
		}

		setStartDate(new Date(start.getTime() + 24 * 60 * 60 * 1000));
		setEndDate(today);
	};

	const handleClick = (dateRange: string) => {
		setActiveDateRange(dateRange);
		calculateDateRange(dateRange);
	};

	return (
		<section className="flex gap-6 mb-6">
			<DateRangeButton
				dateRange="1주"
				onClick={() => handleClick("1주")}
				isActive={activeDateRange === "1주"}
			/>
			<DateRangeButton
				dateRange="1개월"
				onClick={() => handleClick("1개월")}
				isActive={activeDateRange === "1개월"}
			/>
			<DateRangeButton
				dateRange="3개월"
				onClick={() => handleClick("3개월")}
				isActive={activeDateRange === "3개월"}
			/>
			<DateRangeButton
				dateRange="6개월"
				onClick={() => handleClick("6개월")}
				isActive={activeDateRange === "6개월"}
			/>
			<DateRangeButton
				dateRange="1년"
				onClick={() => handleClick("1년")}
				isActive={activeDateRange === "1년"}
			/>
		</section>
	);
}
