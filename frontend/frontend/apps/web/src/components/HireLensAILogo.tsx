type HireLensAILogoProps = {
  className?: string;
};

const GREEN = "#1a3d2e";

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
      <g fill={GREEN}>
        {/* Viewfinder brackets */}
        <path d="M0 5.5V0h5.5v1.75H1.75v3.75H0zm24.5 0V0H19v1.75h3.75v3.75H24.5zm0 21v5.5H19v-1.75h3.75V26.5H24.5zM0 26.5V32h5.5v-1.75H1.75V26.5H0z" />

        {/* Aperture ring */}
        <circle cx="12.25" cy="16" r="9.25" stroke={GREEN} strokeWidth="1.5" fill="none" />

        {/* Aperture blades */}
        <path d="M12.25 8.5c.8 0 1.5.15 2.15.42l-1.1 3.35-2.05-.75a4.1 4.1 0 0 0 1-3.02z" />
        <path d="M17.1 10.1a4.1 4.1 0 0 1 1.65 3.35l-3.35.55 1.05-2.05a4.1 4.1 0 0 0 .65-1.85z" />
        <path d="M17.55 17.35a4.1 4.1 0 0 1-1.65 3.35l-1.05-2.05 3.35.55a4.1 4.1 0 0 0-.65-3.85z" />
        <path d="M12.25 23.5a4.1 4.1 0 0 1-2.15-.42l1.1-3.35 2.05.75a4.1 4.1 0 0 0-1 3.02z" />
        <path d="M7.4 21.9a4.1 4.1 0 0 1-1.65-3.35l3.35-.55-1.05 2.05a4.1 4.1 0 0 0-.65 1.85z" />
        <path d="M6.95 14.65a4.1 4.1 0 0 1 1.65-3.35l1.05 2.05-3.35-.55a4.1 4.1 0 0 0 .65 3.85z" />

        {/* Center star */}
        <path d="M12.25 13.1 12.85 14.55l1.55.1-1.15 1 .45 1.45-1.7-1.05-1.7 1.05.45-1.45-1.15-1 1.55-.1.6-1.45z" />
      </g>

      <text
        x="34"
        y="22.5"
        fill={GREEN}
        fontFamily="Inter, system-ui, sans-serif"
        fontSize="17.5"
        fontWeight="700"
        letterSpacing="-0.02em"
      >
        HireLensAI
      </text>
    </svg>
  );
}
