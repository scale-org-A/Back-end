import { ChallengeCardProps } from "./Challenge";
import {BadgeDetailAPIResponse} from "@/types/Badge.ts";

export interface MyInfoProps {
	content: number;
	title: string;
}

export interface MyPagePostCardProps {
	likedPosts?: MyPagaPostResponseProps[];
	challengePosts?: ChallengeCardProps[];
}

export interface MyPagaPostResponseProps {
	postId: string;
	posterUrl: string;
	likes: string;
	commentsCount: string;
}

export interface MyTabButtonProps {
	name: string;
	isActive: boolean;
	onClick: (e: React.MouseEvent<HTMLButtonElement>) => void;
}

export interface MyProfileImgProps {
	img: string;
}

export interface MyBadgeDTO {
	id: number;
	imgUrl: string;
	title: string;
	description: string;
}

export interface StreaksSummaryDTO {
	createdAt: string;
	count: number;
}

export interface MyProfileSectionProps {
	userId: number;
	email?: string;
	nickname: string;
	imgUrl: string;
	followees: number;
	followings: number;
	total_Likes: number;
	level: number;
	nowLevelExp: number;
	nowLevelMaxExp: number;
	onClick?: (e: React.MouseEvent<HTMLButtonElement>) => void;
	myBadgeDTO?: BadgeDetailAPIResponse[];
	streaksSummaryDTO?: StreaksSummaryDTO[];
}
export type MyJindoProps = {
	createdAt: string;
};

export type MyJindoWithIndexProps = MyJindoProps & {
	count: number;
	level: number;
};

export type MyJindoListProps = {
	jindoList: StreaksSummaryDTO[];
	isOwner?: boolean;
};

export interface MyBadgeListProps {
	myBadges: BadgeDetailAPIResponse[];
	isOwner?: boolean;
}

export interface ProfileChangeDialogProps {
	isOpen: boolean;
	onCancel: () => void;
	onConfirm: (newNickname: string, newImgFile: File | null) => void;
	currentNickname: string;
	currentImgUrl: string;
}

export interface UserHeaderAPIResponse {
	id: number;
	nickname?: string;
	imgURL?: string;
}

export interface Users {
	id: number;
	nickname: string;
	imgURL: string;
}

export interface MyFollowingsAPIReponse {
	maxId: number;
	users: Users[];
	hasMore: boolean;
	totalCount: number;
}

export interface MyFeedsAPIResponse {
	nextCurosr: number;
	posts: MyPagaPostResponseProps[];
	hasMore: boolean;
}

export interface UpdateProfileResponse {
	message: string;
	data: {
		nickname: string;
		image_path: string;
	};
}

export interface ProfileChangeModalProps {
	currentNickname: string;
	currentImg: string;
	isOpen: boolean;
	onCancelClick: (e: React.MouseEvent) => void;
	onConfirmClick: (e: React.MouseEvent) => void;
}
