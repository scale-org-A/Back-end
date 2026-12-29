import { MyTabButtonProps } from "@/types/MyPage";

export default function MyTabButton({
	name,
	isActive,
	onClick,
}: MyTabButtonProps) {
	return (
		<div className="flex items-center justify-center">
			<span
				role="button"
				tabIndex={0}
				onClick={onClick}
				onKeyDown={(e) => {
					if (e.key === "Enter" || e.key === " ") {
						onClick();
					}
				}}
				className={`cursor-pointer transition-all duration-100 text-sm ${
					isActive
						? "font-semibold border-b-2 border-[#111111] dark:border-gray-200"
						: "hover:font-semibold hover:border-b-2 hover:border-[#111111] dark:border-gray-200"
				}`}
			>
				{name}
			</span>
		</div>
	);
}
