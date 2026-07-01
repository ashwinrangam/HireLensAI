# Candidate Profile

Candidate profile UI at `/candidate/profile` within the shared dashboard shell. Renders entirely from mock data — no backend required.

## Sections

| Section | Component | Features |
|---------|-----------|----------|
| Header | `CandidateProfilePage` | Name, headline, location, email |
| Resume | `ResumeSection` | Upload placeholder, filename/status, parsing status |
| Skills | `SkillsSection` | Tag chips, add/edit/remove placeholders, empty state |
| Experience | `ExperienceSection` + `ExperienceCard` | Title, company, dates, location, description |
| Education | `EducationSection` + `EducationCard` | School, degree, field, dates, description |
| Projects | `ProjectsSection` + `ProjectCard` | Name, description, tech stack, link placeholder |

## Mock data

`src/app/profile/mockCandidateProfile.ts` — sample profile for Sarah Chen.

## Empty states

`SkillsSection` renders an empty state when the skills array is empty. Other sections show add placeholders via section headers.

## Development

Visit `http://localhost:5173/candidate/profile` (or your dev server port).
