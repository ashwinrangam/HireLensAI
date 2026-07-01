type HireLensAILogoProps = {
  className?: string;
};

const INK = "#1a2e1f";
const MOSS = "#3d7a52";

/**
 * Flat 2D mark: two forms overlapping into one — "the right people and the
 * right roles finding each other." The shared center is the match.
 */
function MatchMark() {
  return (
    <g>
      {/* Left form — the person */}
      <circle cx="12.5" cy="16" r="8.5" fill={INK} />
      {/* Right form — the role */}
      <circle cx="19.5" cy="16" r="8.5" fill={MOSS} />
      {/* Overlap = the match, lifted out in cream */}
      <g clipPath="url(#hl-left)">
        <circle cx="19.5" cy="16" r="8.5" fill="#f9f8f3" />
      </g>
      {/* Match node */}
      <circle cx="16" cy="16" r="2" fill={INK} />
    </g>
  );
}

export function HireLensAILogo({ className = "h-10 w-auto" }: HireLensAILogoProps) {
  return (
    <svg
      viewBox="0 0 196 32"
      fill="none"
      xmlns="http://www.w3.org/2000/svg"
      className={className}
      role="img"
      aria-label="HireLensAI"
    >
      <defs>
        <clipPath id="hl-left">
          <circle cx="12.5" cy="16" r="8.5" />
        </clipPath>
      </defs>

      <MatchMark />

      {/* Wordmark — serif to match the editorial headings */}
      <text
        x="37"
        y="22"
        fontFamily="'DM Serif Display', Georgia, serif"
        fontSize="19"
        letterSpacing="-0.01em"
      >
        <tspan fill={INK}>HireLens</tspan>
        <tspan fill={MOSS} dx="1">
          AI
        </tspan>
      </text>
    </svg>
  );
}
