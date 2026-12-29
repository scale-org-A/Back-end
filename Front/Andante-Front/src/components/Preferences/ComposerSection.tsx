import { Checkbox } from "@/components/ui/checkbox";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { ComposerSectionProps } from "@/types/Preferences";

// 변경된 composers
const composers = [
	{ tagId: 1, tagName: "슈베르트" },
	{ tagId: 2, tagName: "모차르트" },
	{ tagId: 3, tagName: "쇼팽" },
	{ tagId: 4, tagName: "바흐" },
	{ tagId: 5, tagName: "베토벤" },
];

export default function ComposerSection({
	selected,
	onValueChange,
	onNext,
	onBack,
	onSkip,
}: ComposerSectionProps) {
	const handleCheckboxChange = (composerId: number) => {
		const updated = selected.includes(composerId)
			? selected.filter((id) => id !== composerId)
			: [...selected, composerId];

		onValueChange(updated);
	};

	return (
		<div className="flex flex-col mt-20 gap-5">
			<span className="text-2xl font-bold text-center relative">
				선호하는 작곡가
				<span
					className="absolute left-0 text-sm text-[#888888] leading-8 cursor-pointer"
					onClick={onBack}
					role="button"
					tabIndex={0}
					onKeyPress={(e) => e.key === "Enter" && onBack()}
				>
					뒤로가기
				</span>
				<span className="absolute right-0 text-sm text-[#888888] leading-8">
					2 / 3
				</span>
			</span>

			<div className="flex flex-col gap-3">
				{composers.map((item) => (
					<div
						key={item.tagId}
						className="flex items-center space-x-2 cursor-pointer"
					>
						<Checkbox
							id={String(item.tagId)}
							checked={selected.includes(item.tagId)}
							onCheckedChange={() => handleCheckboxChange(item.tagId)}
						/>
						<label
							htmlFor={String(item.tagId)}
							className="text-sm font-medium cursor-pointer"
						>
							{item.tagName}
						</label>
					</div>
				))}
			</div>

			<Button
				className="w-full rounded-[8px] h-12 mt-1 bg-[#14B8CF] hover:bg-[#14B8CF]"
				onClick={onNext}
			>
				다음
			</Button>
			<span
				className="text-sm text-[#888888] cursor-pointer text-center"
				onClick={onSkip}
				role="button"
				tabIndex={0}
				onKeyPress={(e) => e.key === "Enter" && onSkip()}
			>
				건너뛰기
			</span>
		</div>
	);
}
