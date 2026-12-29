import { Mood } from "./Challenge";

export interface SearchRankCardProps {
	challengeId: number;
	rank: number;
	composer: string;
	song: string;
	likes: number;
	isLiked: boolean;
	level: number;
	similarity?: number;
	instrument: string;
	challengeImgUrl: string;
	moods: Mood[];
}
