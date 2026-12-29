import { Calendar } from "react-calendar";
import "./css/Calendar.css";
import { useEffect, useRef } from "react";
import { DateRangeCalendarProps } from "@/types/Jindo";

type ValuePiece = Date | null;
type Value = ValuePiece | [ValuePiece, ValuePiece];

export default function DateRangeCalendar({
	marker,
	value = new Date(),
	onChange,
	isOpen,
	setOpen,
}: DateRangeCalendarProps) {
	const calendarRef = useRef<HTMLDivElement>(null);

	const handleChange = (newValue: Value) => {
		if (newValue instanceof Date) {
			onChange(newValue);
			setOpen(false); // 날짜 선택 후 캘린더 닫기
		}
	};

	// 바깥 클릭 시 캘린더 닫기
	useEffect(() => {
		const handleClickOutside = (event: MouseEvent) => {
			if (
				calendarRef.current &&
				!calendarRef.current.contains(event.target as Node)
			) {
				setOpen(false);
			}
		};

		if (isOpen) {
			document.addEventListener("mousedown", handleClickOutside);
		}

		return () => {
			document.removeEventListener("mousedown", handleClickOutside);
		};
	}, [isOpen, setOpen]);

	return (
		<section className="relative sm:auto " ref={calendarRef}>
			<button
				type="button"
				onClick={() => setOpen(!isOpen)}
				className="border p-2 bg-white rounded-lg lg:w-56 w-[170px] shadow-custom2  dark:text-gray-700"
				aria-label={`${marker ?? "날짜"} 선택 버튼. 현재 선택된 날짜: ${
					value instanceof Date
						? value.toLocaleDateString()
						: "아직 선택되지 않음"
				}`}
			>
				<span className="font-bold">{marker} : </span>
				<span>
					{value instanceof Date
						? value.toLocaleDateString()
						: "날짜를 선택하세요."}
				</span>
			</button>

			{isOpen && (
				<section
					className="absolute top-full left-1/2 transform -translate-x-1/2 z-10 
									 max-w-sm sm:max-w-xs w-full bg-white shadow-lg rounded-lg"
				>
					<Calendar
						onChange={handleChange}
						value={value}
						locale="ko-KR"
						calendarType="gregory"
						next2Label={null}
						prev2Label={null}
						formatDay={(_, date) =>
							date.toLocaleString("en", { day: "numeric" })
						}
					/>
				</section>
			)}
		</section>
	);
}
