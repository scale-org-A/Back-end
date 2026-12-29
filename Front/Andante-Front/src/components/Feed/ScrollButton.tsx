import { Link } from "react-router";
import { FaArrowUp } from "react-icons/fa6";
import { useState, useEffect } from "react";
import { Button } from "@/components/ui/button";

export default function ScrollButton() {
	const [isScrolled, setIsScrolled] = useState(false);

	useEffect(() => {
		const handleScroll = () => {
			setIsScrolled(window.scrollY > 50);
		};

		window.addEventListener("scroll", handleScroll);
		return () => window.removeEventListener("scroll", handleScroll);
	}, []);

	// 맨 위로 부드럽게 스크롤
	const scrollToTop = () => {
		window.scrollTo({ top: 0, behavior: "smooth" });
	};

	return (
		<>
			{/* 맨 위로 버튼 */}
			{isScrolled && (
				<Button
					onClick={scrollToTop}
					className="
            fixed
            bg-gray-900 hover:bg-gray-700
            dark:bg-gray-500
            // bottom을 사용 + safe-area-inset-bottom 적용
            bottom-[calc(60px+env(safe-area-inset-bottom))]
            right-[10px]
            size-600:right-[calc((100vw-600px)/2+10px)]
            w-10 h-10 
            rounded-full 
            flex items-center justify-center
            z-50
            transition-all 
            duration-300
          "
				>
					<FaArrowUp className="text-white" />
				</Button>
			)}

			{/* 업로드 버튼 */}
			<Button
				asChild
				className={`
          fixed
          bg-[#18C9E2] hover:bg-[#14B8CF]
          bottom-[calc(10px+env(safe-area-inset-bottom))]
          right-[10px]
          size-600:right-[calc((100vw-600px)/2+10px)]
          h-10 
          rounded-full 
          z-50
          transition-all
          duration-300
          ${isScrolled ? "w-10" : "w-20"}
        `}
			>
				<Link to="/feed/upload">{isScrolled ? "+" : "+ 업로드"}</Link>
			</Button>
		</>
	);
}
