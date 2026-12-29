import {FaLock} from "react-icons/fa";
import {BadgeCardProps} from "@/types/Badge.ts";

export default function BadgeCard({imgUrl, isGet}: BadgeCardProps) {
    return (
        <div className="w-full h-full flex-shrink-0 rounded-[24px] bg-[#F7F7F7] dark:bg-gray-700 shadow-[0px_2px_8px_0px_rgba(0,0,0,0.08)] dark:shadow-[0px_2px_8px_0px_rgba(0,0,0,0.25)] flex items-center justify-center relative">
            <img
                src={imgUrl}
                alt="뱃지"
                className={`w-[80%] h-[80%] object-contain ${isGet ? '' : 'opacity-10 dark:opacity-5'}`}
            />
            {!isGet && <FaLock className="size-[28px] text-[#7D7D7D] dark:text-gray-400 absolute"/>}
        </div>
    );
}