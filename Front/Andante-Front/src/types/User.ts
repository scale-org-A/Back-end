import { MainProfileCardJindoProps } from "@/types/Jindo";
import {BadgeDetailAPIResponse, MainProfileCardBadgeProps} from "@/types/Badge";
import { MyBadgeDTO, StreaksSummaryDTO } from "./MyPage";

export interface UserProfileProps {
	nickname: string;
	imageUrl: string;
}

export interface MainProfileCardProps {
	imageURL: string;
	nickname: string;
	level: number;
	currentExp: number;
	maxExp: number;
	weeklyJindoList: MainProfileCardJindoProps[];
	badgeList: MainProfileCardBadgeProps[];
}

export interface MainProfileCardInfoProps {
	imageURL: string;
	nickname: string;
	level: number;
	nowLevelExp: number;
	nowLevelMaxExp: number;
}

export interface MyMainProfileReponse {
	userId: number;
	email?: string;
	nickname: string;
	img_Url: string;
	level: number;
	nowLevelExp: number;
	nowLevelMaxExp: number;
	followings: number;
	followees: number;
	isFollowing?: boolean;
	total_Likes: number;
	streaksSummaryDTO: StreaksSummaryDTO[];
	myBadgeDTO: BadgeDetailAPIResponse[];
}

export interface LevelUp {
	previousLevel: number;
	nextLevel: number;
	currentExp: number;
	maxExp: number;
	message: string;
}

export interface LevelUpNotificationProps {
	levelUp?: LevelUp;
	onClose?: () => void;
}
