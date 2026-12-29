export default function ChallengeFilteringTag({ tag }: { tag: string }) {
	return (
		<span
			key={tag}
			className="inline-flex cursor-pointer items-center gap-2 px-3 h-7 shadow-custom2 bg-white dark:bg-gray-500 rounded-[16px] font-medium"
		>
			{tag}
		</span>
	);
}
