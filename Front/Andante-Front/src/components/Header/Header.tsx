import { useLocation } from "react-router-dom";
import {
	HeaderBottom,
	HeaderTop,
	HeaderBottomComment,
} from "@/components/Header";
import HeaderBottomChallenge from "./HeaderBottomChallenge";

export default function Header() {
	const location = useLocation();

	const pagesWithBottom = ["/home", "/feed", "/ranking", "/challenge"];
	const shouldShowBottom = pagesWithBottom.includes(location.pathname);

	const pagesContainBottomComment = ["/comments"];
	const shouldShowBottomComment = !pagesContainBottomComment.some((path) =>
		location.pathname.includes(path),
	);

	const challengeRecordPattern = /^\/challenge\/\d+\/records\/\d+$/;
	const shouldShowBottomChallenge = !challengeRecordPattern.test(
		location.pathname,
	);

	return (
		<div className="flex flex-col">
			<HeaderTop
				shouldShowBottom={shouldShowBottom}
				shouldShowBottomComment={shouldShowBottomComment}
				shouldShowBottomChallenge={shouldShowBottomChallenge}
			/>
			{shouldShowBottom && <HeaderBottom />}
			{!shouldShowBottomComment && <HeaderBottomComment />}
			{!shouldShowBottomChallenge && <HeaderBottomChallenge />}
		</div>
	);
}
