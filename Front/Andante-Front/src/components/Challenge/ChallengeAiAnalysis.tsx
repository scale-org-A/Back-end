import { Card } from "@/components/ui/card.tsx";
import ChallengeAiAnalysisComment from "./ChallengeAiAnalysisComment";
import ChallengeUploadTitle from "./ChallengeUploadTitle";

export default function ChallengeAiAnalysis({ aiText }: { aiText: string }) {
	return (
		<div className="flex flex-col gap-3 ">
			<ChallengeUploadTitle boldText="AI는" text="이렇게 분석했어요" />
			<Card className="w-full bg-[#F7F7FA] p-5 space-y-3 text-lg dark:bg-gray-700 dark:text-gray-200">
				<ChallengeAiAnalysisComment
					title="연주 특성"
					comment="터치감이 너무 약한 것 같아요"
				/>

				<ChallengeAiAnalysisComment
					title="연주 스타일"
					comment="다이나믹한 연주를 즐기시네요"
				/>

				<ChallengeAiAnalysisComment title="유사 아티스트" comment="베토밴" />
			</Card>
		</div>
	);
}
