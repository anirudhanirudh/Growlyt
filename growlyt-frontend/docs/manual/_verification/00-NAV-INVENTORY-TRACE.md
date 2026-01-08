# Navigation Inventory Trace

## Source File
- Location: `/src/components/layouts/app-shell.tsx`
- Contains: Main navigation structure for the Growlyt application

## Navigation Items Documented

The following navigation items were identified and documented:

| Nav Item | Manual Section | Status |
|----------|---------------|--------|
| Dashboard | 01-DASHBOARD.md | Documented |
| Websites | 02-WEBSITES.md | Documented |
| Content | 03-CONTENT.md | Documented |
| SEO | 04-SEO.md | Documented |
| CRO | 05-CRO.md | Documented |
| Local SEO | 06-LOCAL-SEO.md | Documented |
| Distribution | 07-DISTRIBUTION.md | Documented |
| Leads | 08-LEADS.md | Documented |
| Competitors | 09-COMPETITORS.md | Documented |
| Analytics | 10-ANALYTICS.md | Documented |
| Assistant | 11-ASSISTANT.md | Documented |
| Free Tools | 12-FREE-TOOLS.md | Documented |
| Integrations | 13-INTEGRATIONS.md | Documented |
| Agency | 14-AGENCY.md | Documented |
| Settings | 15-SETTINGS.md | Documented |
| Help | 16-HELP.md | Documented |

## Additional Files

| File | Purpose |
|------|---------|
| 00-START-HERE.md | Navigation overview and manual introduction |

## Verification Method

1. Read app-shell.tsx to identify all navigation items
2. Cross-referenced with app directory structure
3. Read each page component to understand features
4. Created documentation for each identified section

## Total Coverage

- Navigation items identified: 16
- Manual files created: 17 (including START-HERE)
- Coverage: 100%

## Notes

- Settings page redirects to /settings/profile - documented all three settings sub-sections (Profile, Organization, Billing)
- Agency section only visible for agency accounts
- Some pages use seed data for demonstration when backend is not connected
