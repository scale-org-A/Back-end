import { MyMainProfileReponse } from "@/types/User";
import MainProfileCardBadgeList from "./MainProfileCardBadgeList";
import MainProfileCardWeeklyJindoList from "./MainProfileCardWeeklyJindoList";
import MainProfileCardInfo from "./MainProfileCardInfo";
import MainProfileCardInfoSkeleton from "./MainProfileCardInfoSkeleton";
import MainProfileCardWeeklyJindoListSkeleton from "./MainProfileCardWeeklyJindoListSkeleton";
import MainProfileCardBadgeListSkeleton from "./MainProfileCardBadgeListSkeleton";

interface MainProfileCardProps {
	mainProfileData: MyMainProfileReponse;
	isMyMainProfileLoading: boolean;
}

export default function MainProfileCard({
	mainProfileData,
	isMyMainProfileLoading,
}: MainProfileCardProps) {
	return (
		<div className="mt-5 flex flex-col shadow-custom rounded-2xl dark:bg-gray-700">
			{isMyMainProfileLoading ? (
				<div className="mt-5 flex flex-col shadow-custom rounded-2xl dark:bg-gray-700">
					<MainProfileCardInfoSkeleton />
					<MainProfileCardWeeklyJindoListSkeleton />
					<MainProfileCardBadgeListSkeleton />
				</div>
			) : (
				mainProfileData && (
					<div>
						<MainProfileCardInfo
							nickname={mainProfileData.nickname}
							imageURL={mainProfileData.img_Url}
							level={mainProfileData.level}
							nowLevelExp={mainProfileData.nowLevelExp}
							nowLevelMaxExp={mainProfileData.nowLevelMaxExp}
						/>
						<MainProfileCardWeeklyJindoList
							weeklyJindoList={mainProfileData.streaksSummaryDTO}
						/>
						<MainProfileCardBadgeList badgeList={mainProfileData.myBadgeDTO} />
					</div>
				)
			)}
		</div>
	);
}
