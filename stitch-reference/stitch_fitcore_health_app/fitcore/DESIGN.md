---
name: FitCore
colors:
  surface: '#f8faf9'
  surface-dim: '#d8dada'
  surface-bright: '#f8faf9'
  surface-container-lowest: '#ffffff'
  surface-container-low: '#f2f4f3'
  surface-container: '#eceeed'
  surface-container-high: '#e6e9e8'
  surface-container-highest: '#e1e3e2'
  on-surface: '#191c1c'
  on-surface-variant: '#404847'
  inverse-surface: '#2e3131'
  inverse-on-surface: '#eff1f0'
  outline: '#717977'
  outline-variant: '#c0c8c7'
  surface-tint: '#3b6663'
  primary: '#3b6663'
  on-primary: '#ffffff'
  primary-container: '#b2dfdb'
  on-primary-container: '#396461'
  inverse-primary: '#a2cfcb'
  secondary: '#4a654e'
  on-secondary: '#ffffff'
  secondary-container: '#c9e7ca'
  on-secondary-container: '#4e6952'
  tertiary: '#516161'
  on-tertiary: '#ffffff'
  tertiary-container: '#c8dad9'
  on-tertiary-container: '#4f605f'
  error: '#ba1a1a'
  on-error: '#ffffff'
  error-container: '#ffdad6'
  on-error-container: '#93000a'
  primary-fixed: '#beebe7'
  primary-fixed-dim: '#a2cfcb'
  on-primary-fixed: '#00201e'
  on-primary-fixed-variant: '#224e4b'
  secondary-fixed: '#cceacd'
  secondary-fixed-dim: '#b1ceb2'
  on-secondary-fixed: '#07200e'
  on-secondary-fixed-variant: '#334d37'
  tertiary-fixed: '#d4e6e5'
  tertiary-fixed-dim: '#b8cac9'
  on-tertiary-fixed: '#0e1e1e'
  on-tertiary-fixed-variant: '#3a4a49'
  background: '#f8faf9'
  on-background: '#191c1c'
  surface-variant: '#e1e3e2'
typography:
  display-metrics:
    fontFamily: Inter
    fontSize: 48px
    fontWeight: '700'
    lineHeight: 56px
    letterSpacing: -0.02em
  headline-lg:
    fontFamily: Inter
    fontSize: 32px
    fontWeight: '600'
    lineHeight: 40px
  headline-lg-mobile:
    fontFamily: Inter
    fontSize: 28px
    fontWeight: '600'
    lineHeight: 36px
  title-md:
    fontFamily: Inter
    fontSize: 18px
    fontWeight: '500'
    lineHeight: 24px
  body-md:
    fontFamily: Inter
    fontSize: 16px
    fontWeight: '400'
    lineHeight: 24px
  label-sm:
    fontFamily: Inter
    fontSize: 12px
    fontWeight: '600'
    lineHeight: 16px
rounded:
  sm: 0.25rem
  DEFAULT: 0.5rem
  md: 0.75rem
  lg: 1rem
  xl: 1.5rem
  full: 9999px
spacing:
  base: 8px
  container-padding: 24px
  gutter: 16px
  section-gap: 40px
---

## Brand & Style
The design system is rooted in a philosophy of "Restorative Vitality." It balances the precision of a health-tracking tool with the tranquility of a wellness sanctuary. The target audience includes health-conscious individuals seeking a focused, low-friction experience that reduces data-anxiety.

The style is a refined evolution of **Modern Material Design 3**, leaning heavily into **Minimalism** with a touch of **Soft-Ui**. It prioritizes high-legibility metrics and generous whitespace to create a "breathable" interface. Movement and progress are visualized through smooth, organic gradients rather than harsh lines, ensuring the emotional response is one of calm encouragement and steady growth.

## Colors
The palette utilizes "Aquatic Botanicals"—a blend of soft teals and mint greens designed to lower heart rate and improve focus. 

- **Primary (#B2DFDB):** Used for main action buttons and active states.
- **Secondary (#C8E6C9):** Used for success states, health-positive metrics, and secondary accents.
- **Tertiary (#E0F2F1):** Used for large container backgrounds and subtle section highlights.
- **Neutral:** A slightly "cool" off-white for light mode to prevent eye strain, transitioning to a deep charcoal-blue in dark mode.

Progress indicators should utilize linear gradients transitioning from Secondary to Primary to represent a journey toward a goal.

## Typography
This design system utilizes **Inter** for its systematic clarity and modern neutral tone. 

A custom level, `display-metrics`, is introduced for key data points (steps, calories, heart rate). These should always use a heavier weight and tighter letter-spacing to emphasize achievement. For body text, maintain a standard 16px base to ensure accessibility for all age groups. Labels use a slightly heavier weight and increased tracking to remain legible even at small sizes on dense data dashboards.

## Layout & Spacing
The layout follows a **Fluid Grid** model with a distinct emphasis on vertical rhythm. 

- **Mobile:** 4-column grid with 24px side margins. 
- **Desktop:** 12-column centered grid with a maximum content width of 1200px.

Spacing follows an 8px incremental scale. To achieve the "generous whitespace" requirement, section headers should have a minimum of 40px (section-gap) of clearance from the previous element. Cards and containers use 24px internal padding to ensure content never feels cramped.

## Elevation & Depth
In line with Material 3 principles, this design system uses **Tonal Layers** rather than heavy shadows to indicate hierarchy.

- **Level 0 (Surface):** The base background color.
- **Level 1 (Cards):** A subtle tint change or a very soft, diffused shadow (0px 4px 20px, 4% opacity black) to lift the card.
- **Floating Action Buttons:** Use a slightly more pronounced shadow (0px 8px 24px, 8% opacity black) to indicate primary interactivity.

Glassmorphism is applied sparingly: only for sticky top navigation bars and bottom tab bars, using a `backdrop-filter: blur(12px)` and 80% opacity of the surface color.

## Shapes
The shape language is defined by the **Rounded (16px)** preset. This specific radius (1.0rem) is applied to all primary containers, activity cards, and input fields to soften the "clinical" feel of health data.

- **Buttons:** Fully pill-shaped for high affordance.
- **Cards:** 16px (rounded-lg).
- **Selection Controls:** 4px (rounded-sm) for checkboxes, circular for radio buttons.

## Components
- **Buttons:** Primary buttons are pill-shaped, using the Primary color with dark-teal text. No high-contrast borders; depth is provided by subtle color fills.
- **Cards:** The central component for health data. Must include 24px padding and 16px corner radius. In dark mode, cards should be one step lighter than the background surface.
- **Progress Bars:** Thicker 12px tracks with fully rounded ends. Use a gradient fill from Secondary to Primary.
- **Chips:** Used for workout tags or filters. Low-contrast backgrounds (Tertiary) with 12px horizontal padding.
- **Input Fields:** Outlined with a soft 1px border in the Primary color when focused. The background of the field should be slightly darker/lighter than the surface to provide a clear target area.
- **Metrics Display:** A specialized component combining `display-metrics` typography with a `label-sm` unit descriptor (e.g., "BPM" or "KCAL") positioned below or to the side.