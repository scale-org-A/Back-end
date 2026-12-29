import { ChallengeAiAnalysisCommentProps } from "@/types/Challenge";

export default function ChallengeAiAnalysisComment({
	title,
	comment,
}: ChallengeAiAnalysisCommentProps) {
	return (
		<section>
			<h3 className="font-bold ">{title}</h3>
			<p className="text-gray-500 dark:text-gray-300">{comment}</p>
		</section>
	);
}
