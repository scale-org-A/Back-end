import { Tag } from "@/components/Tag/index.ts";
import { ChallengeFilteringTagProps } from "@/types/Tag.ts";
import { Button } from "@/components/ui/button.tsx";

const categories = [
	{
		id: "difficulty",
		title: "난이도",
		tags: [
			{ tagId: 1, tagName: "초급" },
			{ tagId: 2, tagName: "중급" },
			{ tagId: 3, tagName: "고급" },
		],
	},
	{
		id: "mood",
		title: "분위기",
		tags: [
			{ tagId: 1, tagName: "낭만적인" },
			{ tagId: 2, tagName: "행복한" },
			{ tagId: 3, tagName: "슬픈" },
			{ tagId: 4, tagName: "편안한" },
			{ tagId: 5, tagName: "활기찬" },
			{ tagId: 6, tagName: "유쾌한" },
			{ tagId: 7, tagName: "축하하는" },
			{ tagId: 8, tagName: "비극적인" },
			{ tagId: 9, tagName: "열정적인" },
			{ tagId: 10, tagName: "극적인" },
		],
	},
	{
		id: "composer",
		title: "작곡가",
		tags: [
			{ tagId: 1, tagName: "슈베르트" },
			{ tagId: 2, tagName: "모차르트" },
			{ tagId: 3, tagName: "쇼팽" },
			{ tagId: 4, tagName: "바흐" },
			{ tagId: 5, tagName: "베토벤" },
		],
	},
];

export default function ChallengeFilteringTag({
	onTagClick,
	selectedTags,
	onReset,
}: ChallengeFilteringTagProps) {
	return (
		<div className="space-y-6">
			<div className="space-y-3">
				{categories.map(({ id, title, tags }) => (
					<div key={title} className="space-y-1.5">
						<div className="font-semibold">{title}</div>
						<div className="flex flex-wrap gap-2">
							{tags.map((tagObj) => {
								const isSelected = selectedTags[id].includes(tagObj.tagId);

								return (
									<Tag
										key={tagObj.tagId}
										tag={tagObj}
										isSelected={isSelected}
										onClick={(tagId) => onTagClick(tagId, id)}
									/>
								);
							})}
						</div>
					</div>
				))}
			</div>
			<Button
				onClick={onReset}
				className="bg-black text-white dark:bg-gray-500 dark:text-white"
			>
				초기화
			</Button>
		</div>
	);
}
