import { FaArrowRight } from "react-icons/fa";
import { ChallengeSuggestionPromptProps } from "@/types/Feed.ts";
import { Card } from "@/components/ui/card.tsx";

export default function ChallengeSuggestionPrompt({
    text,
    img,
    onClick,
}: ChallengeSuggestionPromptProps) {
    return (
        <Card
            className="flex w-fit cursor-pointer group transition-all duration-300 hover:scale-[1.02] hover:shadow-lg dark:hover:shadow-gray-800 dark:bg-gray-700"
            onClick={onClick}
        >
            <div className="flex items-center gap-2 px-4 py-2 relative overflow-hidden">
                <span className="transition-colors group-hover:text-[#0288A6] dark:group-hover:text-[#14B8CF]">
                    {text}
                </span>
                <FaArrowRight 
                    className="text-[#0288A6] dark:text-[#14B8CF] transition-all duration-300 
                    group-hover:translate-x-1 group-hover:scale-110" 
                />
                <div className="absolute inset-0 bg-gradient-to-r from-[#0288A6]/0 to-[#0288A6]/5 
                    dark:from-[#14B8CF]/0 dark:to-[#14B8CF]/5 opacity-0 group-hover:opacity-100 
                    transition-opacity duration-300" 
                />
            </div>
        </Card>
    );
}