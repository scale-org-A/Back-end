import { Card } from "@/components/ui/card.tsx";
import ChallengeUploadTitle from "./ChallengeUploadTitle";

export default function ChallengeOtherAnalysis() {
	return (
		<div className="flex flex-col gap-3">
			{/* 제목 */}
			<ChallengeUploadTitle
				boldText="더 특별한 분석"
				text=" 도 확인해 보세요!"
			/>

			{/* 분석 결과 카드 */}
			<Card className="bg-[#F7F7FA] rounded-2xl p-5 font-semibold text-lg dark:bg-gray-700 ">
				{/* 분석 항목들 */}
				<div className="space-y-6 ">
					{/* 현재 순위 */}
					<div className="flex justify-between items-center">
						<span className="text-gray-900 dark:text-gray-200">
							현재 내 위치는?
						</span>
						<span className="text-[#14B8CF] font-semibold">상위 36%</span>
					</div>

					{/* 유사도 사람 수 */}
					<div className="flex justify-between items-center">
						<span className="text-gray-900 dark:text-gray-200">
							나와 비슷한 유사도를 가진 사람(±5%)
						</span>
						<span className="text-[#14B8CF] font-semibold">126명</span>
					</div>

					{/* 지난 도전 대비 */}
					<div className="flex justify-between items-center">
						<span className="text-gray-900 dark:text-gray-200">
							지난 도전 대비 성장률
						</span>
						<span className="text-[#14B8CF] font-semibold">12%</span>
					</div>

					{/* 챌린지 도전 횟수 */}
					<div className="flex justify-between items-center">
						<span className="text-gray-900 dark:text-gray-200">
							이 챌린지의 평균 도전률
						</span>
						<span className="text-[#14B8CF] font-semibold">5회</span>
					</div>
				</div>
			</Card>
		</div>
	);
}
