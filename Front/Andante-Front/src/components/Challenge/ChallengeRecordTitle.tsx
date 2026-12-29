import { ChallengeRecordTitleProps } from "@/types/Challenge";

export default function ChallengeRecordTitle({
	songTitle,
	nickname,
	selectedOption,
	onSelectChange,
}: ChallengeRecordTitleProps) {
	return (
		<section>
			<h1 className="text-2xl font-bold mb-2 dark:text-gray-200">
				곡명 : {songTitle}
			</h1>

			<section className="flex justify-between">
				<h2 className="text-lg font-bold text-[#14B8CF] mb-1">
					{nickname}님의 챌린지
				</h2>
				<select
					aria-label="그래프 유형 선택"
					value={selectedOption}
					onChange={(e) => onSelectChange(e.target.value)}
					className="border rounded mb-1 ml-3 px-2 text-gray-700 sm:w-auto"
				>
					<option value="line">내 성장 곡선</option>
					<option value="histogram">전체 유사도 분포</option>
				</select>
			</section>

			<h3 className="text-xs font-medium text-[#999999]">
				꾸준히 도전하는 {nickname}님을 응원할게요
			</h3>
		</section>
	);
}
