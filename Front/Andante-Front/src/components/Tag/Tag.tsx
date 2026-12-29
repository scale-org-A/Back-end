import { TagProps } from "@/types/Tag.ts";

export default function Tag({ tag, isSelected, onClick }: TagProps) {
	// tagColor 매핑을 tagId 기준으로 하거나,
	// tagName으로 하거나, 원하는대로 작성
	const tagColor = {
		1: "bg-beginner",
		2: "bg-intermediate",
		3: "bg-advanced",
	};

	const colorClass = ["초급", "중급", "고급"].includes(tag.tagName)
		? tagColor[tag.tagId]
		: "bg-[#18C9E2]";

	return (
		<span
			onClick={() => onClick?.(tag.tagId)}
			className={`inline-flex cursor-pointer items-center px-3 h-7 shadow-custom2 rounded-[16px] font-medium
                ${
									isSelected
										? `${colorClass} text-white`
										: `bg-white dark:bg-gray-500`
								}`}
		>
			{tag.tagName}
		</span>
	);
}
