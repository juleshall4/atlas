import { Field, Screen, Section, useSnapshot } from "ink";
import { arrowOutward } from "ink/icons";
import { markNotesSeen, state } from "../lib/atlas";
import { hasReleaseNotes } from "../lib/release-notes";
import { WhatsNew } from "../lib/whats-new";

export default function Home() {
  const result = useSnapshot(state);
  if (result.status !== "ready") return <Screen title="Atlas" />;
  const { version, whatsNew } = result.data;
  if (whatsNew && hasReleaseNotes(version)) return <WhatsNew version={version} onClose={() => void markNotesSeen()} />;
  return <Screen title="Atlas" rightAction={{ icon: arrowOutward, label: "View guide", url: "https://apps.julian-hall.com/atlas/" }}>
    <Section title="Features">
      <Field label="Keyboard" href="/settings/keyboard" />
      <Field label="Shortcuts" href="/settings/shortcuts" />
      <Field label="Audio" href="/settings/audio" />
      <Field label="Display" href="/settings/display" />
    </Section>
    <Section title="Help">
      <Field label="Send feedback" href="/settings/feedback" />
      <Field label="About" href="/settings/about" />
    </Section>
  </Screen>;
}
