import { lazy, Suspense } from "react";
import JindoDetailSkeleton from "@/components/Jindo/Skeleton/JindoDetailSkeleton";
import DateRangeSection from "@/components/Jindo/DateRangeSection";
import JindoCardSection from "@/components/Jindo/JindoCardSection";
import { ChallengeRecordTable } from "@/components/Challenge";
import JindoAccordion from "@/components/Jindo/JindoAccordion";
import ChallengeRecordSkeleton from "@/components/Challenge/ChallengeRecordSkeleton";
import JindoAccordionSkeleton from "@/components/Jindo/Skeleton/JindoAccordionSkeleton";
import useJindoDetail from "@/hooks/useJindoDetail";

export default function JindoDetail() {
	const {
		expData,
		badgeData,
		statisticsData,
		data,
		expLoading,
		badgeLoading,
		statisticLoading,
		jindoLoading,
		startDate,
		endDate,
		setStartDate,
		setEndDate,
		activeDateRange,
		setActiveDateRange,
		refetchExp,
		refetchBadge,
	} = useJindoDetail();

	// 호버 시 데이터 refetch가 한 번만 일어나도록 처리
	const handleExpHover = () => {
		if (!expData) {
			refetchExp(); // expData가 없으면 refetchExp 호출
		}
	};

	const handleBadgeHover = () => {
		if (!badgeData) {
			refetchBadge(); // badgeData가 없으면 refetchBadge 호출
		}
	};

	return (
		<section className="p-5">
			{jindoLoading ? (
				<JindoDetailSkeleton />
			) : (
				<>
					<p className="text-xl font-bold pb-1 dark:text-gray-200">기간 조회</p>
					<p className="dark:text-gray-500 text-sm text-gray-500 pb-6">
						기간 조회의 범위는 최대 3년까지 가능해요
					</p>
					<DateRangeSection
						startDate={startDate ?? new Date()}
						endDate={endDate}
						setStartDate={setStartDate}
						setEndDate={setEndDate}
						activeDateRange={activeDateRange}
						setActiveDateRange={setActiveDateRange}
					/>

					{jindoLoading ? (
						<JindoDetailSkeleton />
					) : (
						data && (
							<JindoCardSection
								startDate={startDate ?? new Date()}
								endDate={endDate ?? new Date()}
								jindoList={data}
							/>
						)
					)}

					<section className="mt-6">
						{statisticLoading ? (
							<ChallengeRecordSkeleton />
						) : (
							<ChallengeRecordTable
								title="진도 카드 통계"
								items={statisticsData}
							/>
						)}

						{/* EXP와 Badge 정보를 호버 시에만 불러오도록 설정 */}
						{expLoading ? (
							<JindoAccordionSkeleton />
						) : (
							<JindoAccordion
								title="경험치 획득 내역"
								items={expData ?? []}
								startDate={startDate ?? new Date()}
								endDate={endDate ?? new Date()}
								onMouseEnter={handleExpHover} // 호버 시 refetchExp 호출
							/>
						)}
						{badgeLoading ? (
							<JindoAccordionSkeleton />
						) : (
							<JindoAccordion
								title="뱃지 획득 내역"
								items={badgeData ?? []}
								startDate={startDate ?? new Date()}
								endDate={endDate ?? new Date()}
								onMouseEnter={handleBadgeHover} // 호버 시 refetchBadge 호출
							/>
						)}
					</section>
				</>
			)}
		</section>
	);
}
