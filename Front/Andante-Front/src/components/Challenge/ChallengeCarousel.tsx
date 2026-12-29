import { Link } from "react-router";
import { FaChevronRight } from "react-icons/fa";
import { useEffect, useRef, useState } from "react";
import { ChallengeCard } from "@/components/Challenge";
import { ChallengesAPIResponse } from "@/types/Challenge"; // Challenge 타입이 존재한다고 가정

interface ChallengeCarouselProps {
	title: string;
	challenges: ChallengesAPIResponse[];
	imgUrl: string;
}

export default function ChallengeCarousel({
	title,
	challenges,
	imgUrl,
}: ChallengeCarouselProps) {
	const carouselRef = useRef<HTMLDivElement>(null);

	const [hasOverflow, setHasOverflow] = useState(false);

	useEffect(() => {
		const carousel = carouselRef.current;
		if (!carousel) return () => {};

		setHasOverflow(carousel.scrollWidth > carousel.clientWidth);

		const handleWheel = (e: WheelEvent) => {
			if (carousel.scrollWidth > carousel.clientWidth) {
				e.preventDefault();
				carousel.scrollLeft += e.deltaY;
			}
		};

		carousel.addEventListener("wheel", handleWheel, { passive: false });

		return () => {
			carousel.removeEventListener("wheel", handleWheel);
		};
	}, [challenges]);

	return (
		<div className="flex flex-col gap-5 py-8">
			<div className="flex justify-between">
				<div className="flex gap-2 items-center">
					<img
						src={imgUrl}
						alt="play button img"
						className="object-cover object-center size-[24px]"
					/>
					<span className="text-black dark:text-gray-300 font-bold text-2xl">
						<span className="text-[#14B8CF] font-bold">{title} </span>
						챌린지
					</span>
				</div>
			</div>

			<div
				className={`carousel-scrollbar flex gap-[10px] ${
					hasOverflow ? "overflow-x-auto" : "overflow-x-hidden"
				} scrollbar-thin scrollbar-thumb-gray-400 pb-4`}
				ref={carouselRef}
			>
				{challenges.map((challenge) => (
					<div key={challenge.challengeId} className="min-w-[180px]">
						<ChallengeCard
							challengeTitle={challenge.challengeTitle}
							challengeId={challenge.challengeId}
							song={challenge.song}
							likes={challenge.likes}
							isLiked={challenge.isLiked}
							url={challenge.challengeImgUrl}
							similarity={challenge.maxSimilarity}
							challengeImgUrl={challenge.challengeImgUrl}
						/>
					</div>
				))}
			</div>
		</div>
	);
}
