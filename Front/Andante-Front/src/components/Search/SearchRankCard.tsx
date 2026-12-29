import { FaHeart, FaRegHeart } from "react-icons/fa6";
import { Link } from "react-router";
import { SearchRankCardProps } from "@/types/Search";

const getDifficulty = (difficulty: number): string => {
	const levels: { [key: number]: string } = {
		1: "초급",
		2: "중급",
		3: "고급",
	};
	return levels[difficulty] || "초급";
};

const getDifficultyColor = (difficulty: number): string => {
	const difficultyColors: { [key: string]: string } = {
		1: "bg-beginner",
		2: "bg-intermediate",
		3: "bg-advanced",
	};

	return difficultyColors[difficulty] || "#D3D3D3";
};

const getComposerName = (composer: string): string => {
	const composerMap: { [key: string]: string } = {
		베토벤: "beethoven",
		바흐: "bach",
		모차르트: "mochart",
		슈베르트: "shubert",
		쇼팽: "chopin",
	};

	return composerMap[composer] || "default";
};

export default function SearchRankCard({
	challengeId,
	rank,
	composer,
	song,
	likes,
	isLiked,
	level,
	similarity,
	instrument,
	moods,
	challengeImgUrl,
}: SearchRankCardProps) {
	const difficulty = getDifficulty(level);
	const composerName = getComposerName(composer);
	const difficultyColor = getDifficultyColor(level);
	return (
		<Link to={`/challenge/${challengeId}`}>
			<div className="flex py-2 h-20 ">
				<div className="flex w-[30px] items-center">
					<span className="font-semibold">{rank}</span>
				</div>
				<div className="flex items-center justify-center ">
					<img
						className="w-16 h-16 rounded-2xl"
						src={challengeImgUrl}
						alt={`${composerName}${level}`}
					/>
				</div>
				<div className="flex flex-col flex-1 gap-1 ml-3">
					<span className="text-sm font-light">
						<span className="text-[#999999]">{composer} </span>
						{song}
					</span>
					<div className="flex items-center gap-2">
						<div className="flex items-center gap-0.5">
							{isLiked ? (
								<FaHeart size={12} className="text-[#FF6F61]" />
							) : (
								<FaRegHeart size={12} className="text-[#FF6F61]" />
							)}

							<span className="text-xs text-[#666666] ">{likes}</span>
						</div>
						<div className="flex items-center justify-between flex-grow">
							<span
								className={`h-4 ${difficultyColor} px-1.5 rounded-2xl text-xs text-white font-base`}
							>
								{difficulty}
							</span>
							{similarity && (
								<span className="h-4 bg-[#14B8CF] px-1.5 rounded-2xl text-xs text-white font-base">
									{similarity}%
								</span>
							)}
						</div>
					</div>
					<div className="flex gap-2">
						<span className="text-xs">#{instrument}</span>
						{moods.map((mood) => (
							<span key={mood.moodId} className="text-xs">
								#{mood.type}
							</span>
						))}
					</div>
				</div>
			</div>
		</Link>
	);
}
