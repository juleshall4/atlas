import type { SpeakerProfile, State } from "../../lib/atlas";
import { ChoicePage } from "../../lib/choice";

const profiles: { value: SpeakerProfile; label: string }[] = [
  { value: "atlas", label: "Atlas" },
  { value: "clear", label: "Clear" },
  { value: "warm", label: "Warm" },
  { value: "voice", label: "Voice" },
  { value: "natural", label: "Natural" },
  { value: "quiet", label: "Quiet" },
  { value: "heybroo0", label: "heybroo0" },
];

export const speakerProfileLabel = ({ speakerProfile }: State) =>
  profiles.find(profile => profile.value === speakerProfile)?.label ?? profiles[0].label;

export default function SpeakerProfilePage() {
  return <ChoicePage title="Profile"
    options={profiles}
    read={({ speakerProfile }) => speakerProfile}
    write={speakerProfile => ({ speakerProfile })} />;
}
