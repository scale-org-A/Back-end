import {useQuery} from "@tanstack/react-query";
import { IoMusicalNotes } from "react-icons/io5";
import { Link } from "react-router";
import { FaChevronRight } from "react-icons/fa";
import { useEffect, useRef } from "react";
import {ChallengeCard} from "@/components/Challenge";
import { FeedDetailSongProps } from "@/types/Feed";
import {getComposerChallengesAPI} from "@/api/challenge.ts";

export default function FeedDetailSongInfo({ song }: FeedDetailSongProps) {
	const carouselRef = useRef<HTMLDivElement>(null);
	const { data: composerChallenges } = useQuery({
		queryKey: ['composerChallenges', song.composer],
		queryFn: () => getComposerChallengesAPI(song.songId, song.composer),
		enabled: !!song.composer
	});

	useEffect(() => {
		const carousel = carouselRef.current;
		if (!carousel) {
			return () => {};
		}

		const handleWheel = (e: WheelEvent) => {
			e.preventDefault();
			carousel.scrollLeft += e.deltaY;
		};

		carousel.addEventListener("wheel", handleWheel, { passive: false });

		return () => {
			carousel.removeEventListener("wheel", handleWheel);
		};
	}, []);

	return (
		<div className="flex flex-col gap-5 py-8 px-4">
			{composerChallenges && composerChallenges.length > 0 && (
				<>
					<div className="flex justify-between">
						<div className="flex gap-2 items-center">
							<IoMusicalNotes className="text-[#14B8CF] size-[24px]" />
							<span className="text-black dark:text-gray-300 font-bold text-2xl">
								<span className="text-[#14B8CF] font-bold">{song.composer}</span>
								의 다른 챌린지
							</span>
						</div>
						<div className="flex justify-center items-center">
							<Link to="/challenge">
								<FaChevronRight className="size-5 cursor-pointer text-[#666666]" />
							</Link>
						</div>
					</div>
					<div
						className="carousel-scrollbar flex gap-[10px] overflow-x-auto scrollbar-thin scrollbar-thumb-gray-400 pb-4"
						ref={carouselRef}
					>
						{composerChallenges.map((challenge) => (
							<div key={challenge.challengeId} className="min-w-[180px]">
								<ChallengeCard
									challengeId={challenge.challengeId}
									challengeTitle={challenge.challengeTitle}
									song={challenge.song}
									challengeImgUrl={challenge.challengeImgUrl}
								/>
							</div>
						))}
					</div>
				</>
			)}
		</div>
	);
}
