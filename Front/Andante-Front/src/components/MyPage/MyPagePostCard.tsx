import { Link } from "react-router";
import { AiFillLike } from "react-icons/ai";
import { MyPagaPostResponseProps } from "@/types/MyPage";

export default function MyPagePostCard({
	postId,
	posterUrl,
	likes,
	commentsCount,
}: MyPagaPostResponseProps) {
	return (
		<Link to={`/feed/${postId}`} className="group relative">
			<img
				src={`${posterUrl}`}
				aria-label={`${postId} 게시글 썸네일`}
				className="rounded-2xl w-[180px] h-[180px]"
			/>
			<section className="absolute inset-0 flex rounded-2xl items-center justify-center px-4 bg-black/50 text-white opacity-0 transition-opacity group-hover:opacity-100  w-[180px] h-[180px] ">
				<div className="flex items-center gap-2 mr-2">
					<AiFillLike />
					<p>{likes}</p>
				</div>

				<div className="flex items-center gap-2">
					<img
						src="/src/assets/images/speech_bubble.png"
						alt="댓글 수"
						className="w-4 h-4"
					/>
					<p>{commentsCount}</p>
				</div>
			</section>
		</Link>
	);
}
