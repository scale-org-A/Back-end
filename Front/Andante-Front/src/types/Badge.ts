import { MyBadgeDTO } from "./MyPage";

export interface BadgeCardProps {
	badgeId?: number;
	imgUrl?: string;
	isGet: boolean;
}

export interface BadgeDetailAPIResponse {
	badgeId: number;
	title: string;
	description: string;
	exp: string;
	createdAt: string;
}

export interface BadgeDetailProps {
	id: string;
	isGet: boolean;
	onClose: () => void;
}

export interface BadgeListAPIResponse {
	badges: BadgeCardProps[];
}

export interface MainProfileCardBadgeListProps {
	badgeList: BadgeDetailAPIResponse[];
}

export interface MainProfileCardBadgeProps {
	title: string;
	imageURL: string;
}

export interface BadgeAcquisitionNotificationProps {
	badge: BadgeDetailAPIResponse;
	onClose: () => void;
}
