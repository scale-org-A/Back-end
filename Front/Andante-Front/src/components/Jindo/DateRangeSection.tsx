import { useState, useRef } from "react";
import DateRangeButtonSection from "./DateRangeButtonSection";
import DateRangeCalendar from "./DateRangeCalendar";
import { DateRangeSectionProps } from "@/types/Jindo";

export default function DateRangeSection({
	startDate,
	endDate,
	setStartDate,
	setEndDate,
	activeDateRange,
	setActiveDateRange,
}: DateRangeSectionProps) {
	const [openCalendar, setOpenCalendar] = useState<"start" | "end" | null>(
		null,
	);

	return (
		<section>
			<DateRangeButtonSection
				setStartDate={setStartDate}
				setEndDate={setEndDate}
				activeDateRange={activeDateRange}
				setActiveDateRange={setActiveDateRange}
			/>

			<section className="mt-10 flex items-center justify-between ">
				<DateRangeCalendar
					marker="시작"
					value={startDate ?? new Date()}
					onChange={setStartDate}
					isOpen={openCalendar === "start"}
					setOpen={(isOpen) => setOpenCalendar(isOpen ? "start" : null)}
				/>
				<p>~</p>

				<DateRangeCalendar
					marker="종료"
					value={endDate ?? new Date()}
					onChange={setEndDate}
					isOpen={openCalendar === "end"}
					setOpen={(isOpen) => setOpenCalendar(isOpen ? "end" : null)}
				/>
			</section>
		</section>
	);
}
