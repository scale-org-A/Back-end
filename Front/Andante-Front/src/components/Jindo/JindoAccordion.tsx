import { useState } from "react";
import { MdArrowDropDown } from "react-icons/md";
import {
	JindoAccordionProps,
	UserBadgePros,
	UserExpsProps,
} from "@/types/Jindo";

export default function JindoAccordion({
	title,
	items,
	startDate,
	endDate,
	onMouseEnter,
}: JindoAccordionProps) {
	const [isOpen, setIsOpen] = useState(false);

	const toggleOpen = () => {
		setIsOpen((prev) => !prev);
	};

	return (
		<section className=" mb-3 dark:bg-gray-800">
			<button
				type="button"
				onClick={toggleOpen}
				onMouseEnter={() => onMouseEnter}
				aria-expanded={isOpen}
				className="bg-white w-full text-left flex items-center justify-between py-2 border-b border-[#DCDCC] dark:bg-gray-800"
			>
				<p className="text-[#14b8cf] font-semibold text-xl">{title}</p>
				<MdArrowDropDown
					className={`size-8 transform transition-transform duration-200 ${
						isOpen ? "rotate-180" : ""
					}`}
				/>
			</button>

			{isOpen && (
				<section className="px-4 py-4 ">
					{(items as UserExpsProps).userExps &&
						(items as UserExpsProps).userExps
							.filter((item) => {
								const createdAt = new Date(item.createdAt);
								const start = new Date(startDate); // startDate를 Date 객체로 변환
								const end = new Date(endDate); // endDate를 Date 객체로 변환
								return createdAt >= start && createdAt <= end; // startDate와 endDate 사이에 있는지 확인
							})
							.sort((a, b) => {
								const dateA = new Date(a.createdAt);
								const dateB = new Date(b.createdAt);
								return dateB.getTime() - dateA.getTime(); // 내림차순
							})
							.map((item) => (
								<div
									key={item.id}
									className="flex flex-row justify-between pb-1 dark:text-[#888888]"
								>
									<p className="flex-1 text-left">
										{item.createdAt.split(" ")[0]}
									</p>
									<p className="flex-1 text-center ">{item.description}</p>
									<p className="flex-1 text-right">{item.exp}</p>
								</div>
							))}
					{(items as UserBadgePros).badges &&
						(items as UserBadgePros).badges
							.filter((item) => {
								const createdAt = new Date(item.createdAt);
								const start = new Date(startDate); // startDate를 Date 객체로 변환
								const end = new Date(endDate); // endDate를 Date 객체로 변환
								return createdAt >= start && createdAt <= end; // startDate와 endDate 사이에 있는지 확인
							})
							.sort((a, b) => {
								const dateA = new Date(a.createdAt);
								const dateB = new Date(b.createdAt);
								return dateB.getTime() - dateA.getTime(); // 내림차순
							})
							.map((item) => (
								<div
									key={item.id}
									className="flex flex-row justify-between pb-1 dark:text-[#888888]"
								>
									<p className="flex-1 text-left">
										{item.createdAt.split(" ")[0]}
									</p>
									<p className="flex-1 text-right">{item.title}</p>
								</div>
							))}
				</section>
			)}
		</section>
	);
}
