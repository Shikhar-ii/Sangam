<div align="center">

# sangam.

**Where people and experiences meet.**
*Real plans. Real people. Real life.*

<img src="docs/screenshots/hero.png" alt="Sangam on iPhone: Explore, Match, Plan, Chat and Profile" width="100%">

<sub>Demo screens shown in an iPhone layout · fictional people and data</sub>

</div>

---

## See how it looks

### Explore · Match · Plan

<table>
<tr>
<td align="center" width="33%"><img src="docs/screenshots/explore-featured.png" width="260"><br><b>Explore</b><br><sub>Featured plan, activity categories, search</sub></td>
<td align="center" width="33%"><img src="docs/screenshots/match.png" width="260"><br><b>Match</b><br><sub>Find your people, filtered by activity</sub></td>
<td align="center" width="33%"><img src="docs/screenshots/plan.png" width="260"><br><b>Plan</b><br><sub>Create a plan with a destination or postal code</sub></td>
</tr>
</table>

### Recommendations · Chat · Profile

<table>
<tr>
<td align="center" width="33%"><img src="docs/screenshots/explore-for-you.png" width="260"><br><b>For you</b><br><sub>Personal picks with date, price, distance and spots left</sub></td>
<td align="center" width="33%"><img src="docs/screenshots/chat.png" width="260"><br><b>Chat</b><br><sub>Direct and group conversations with unread counts</sub></td>
<td align="center" width="33%"><img src="docs/screenshots/profile.png" width="260"><br><b>Profile</b><br><sub>Bio, languages and verification badge</sub></td>
</tr>
</table>

### Settings · Location · Demo accounts

<table>
<tr>
<td align="center" width="33%"><img src="docs/screenshots/profile-settings.png" width="260"><br><b>My interests</b><br><sub>Availability, Travel Mode, Safety Center, privacy</sub></td>
<td align="center" width="33%"><img src="docs/screenshots/discovery-location.png" width="260"><br><b>Discovery location</b><br><sub>Home city and Travel mode</sub></td>
<td align="center" width="33%"><img src="docs/screenshots/switch-account.png" width="260"><br><b>Switch account</b><br><sub>Try the app as different demo members</sub></td>
</tr>
</table>

---

## What is Sangam?

Sangam helps adults choose an activity, invite other people and coordinate a real-world outing. The activity comes first; the connection comes second. It is not a dating app and it is not a social feed.

## What you can see in the screens

| Area | What it does |
|---|---|
| **Explore** | Headline *Go somewhere. Meet someone.*, a search field, scrollable categories (Hiking, Food & drink, Music, Sports, Travel, Arts, Photography, Wellness), a featured plan and personal picks. Each card shows date and time, price, distance, who is going and how many spots are left. |
| **Travel mode** | A shortcut on Explore and in the location screen to explore another city before you arrive. |
| **Match** | *Find your people* with **For you** and **Requests** tabs, activity filters, and people shown next to the plan they are hosting, with a verified badge. |
| **Plan** | *Your next memory starts here.* Plan title, activity, and a destination search that accepts a city or postal code, with quick destination cards (San Francisco, Rome, New York, Death Valley). |
| **Chat** | Search, filters (All, Direct, Groups, Unread), direct and plan-group conversations, timestamps and unread badges. |
| **Profile** | Photo, age, city, bio, languages and a verified badge, plus interests, Availability, Travel Mode, Safety Center and Settings & privacy. |
| **Discovery location** | Only the city is shown on your profile. Set your home city or use Travel mode to look elsewhere temporarily. |
| **Demo accounts** | Switch between fictional members (Maya, Leo, Sofia) and a fictional moderator (Theo). |

A dark, premium look with violet accents, editorial serif headings and rounded cards.

## Try both sides of a plan

1. As **Maya**, open *Golden Gate Sunset Hike* and choose **Request to join**.
2. Go to **Profile → Switch demo account → Leo**, open the same hike and approve Maya under *Join requests*.
3. Open the group chat and send a meeting suggestion, then switch back to Maya to see it.
4. In **Explore**, tap the plane icon, pick **Rome, Italy**, and choose **Explore Rome**.
5. In **Plan**, pick a city or enter `92328` for Death Valley and preview before publishing.

## Run it

**Quickest:** open `preview/Sangam.html` in a current browser. Try a 390 px wide window for the phone layout.

**Develop locally** (Expo, React Native, TypeScript):

```bash
cd mobile
npm ci
npm run check
npx expo start
```

**On your phone:** run `npx expo start` and open the project in Expo Go on the same Wi-Fi.

> **Android APK / iOS build:** no installable APK or App Store build has been published yet. See `ANDROID.md` and `IOS.md` for emulator, simulator and signing steps.

## About the screenshots

The pictures above are taken from the browser demo and recomposed into an iPhone layout (status bar, header and tab bar rearranged from the same elements). They are not native device captures. All people, plans, messages and photos are illustrative and fictional. The local demo has no real tickets, identity checks or server accounts.

## Project map

User experience: `PRD.md`, `DESIGN.md`, `DESIGN_SYSTEM.md`, `WIREFRAMING.md`, `UX_WORKFLOW.md` · Application: `ARCHITECTURE.md`, `MATCHING_ALGORITHM.md` · Services: `API.md`, `DATABASE.md`, `SECURITY.md` · Delivery: `TESTING.md`, `DEPLOYMENT.md`, `ROADMAP.md`, `CONTRIBUTING.md`.

External services, trademark clearance and release builds are separate launch tasks. No public release has been made.
