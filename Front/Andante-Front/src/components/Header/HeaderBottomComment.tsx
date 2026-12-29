import { useState } from "react";
import { FaArrowLeft } from "react-icons/fa6";
import { Link, useLocation } from "react-router";

export default function HeaderBottomComment() {
	const location = useLocation();

	const [goBack] = useState(location.pathname.replace(/\/comments$/, ""));

	return (
		<div className="h-[50px] py-3 border-b border-b-[#E8E8E8] dark:border-b-gray-600 px-5">
			<div className="flex justify-center relative">
				<Link to={goBack}>
					<FaArrowLeft className="absolute size-4 left-0 top-[5px] dark:text-gray-400" />
				</Link>
				<p className="text-base font-bold leading-[26px] dark:text-gray-400">
					댓글
				</p>
			</div>
		</div>
	);
}
