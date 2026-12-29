export default function ChallengeCardTag({ tag }: { tag: string }) {
	return (
		<span className="h-4 bg-[#F7F7F7] dark:bg-gray-500 px-1.5 rounded-2xl text-[10px] text-gray-700 dark:text-gray-200 font-thin">
			{tag}
		</span>
	);
}
