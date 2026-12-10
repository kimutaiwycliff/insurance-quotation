import Link from "next/link";

import { cn } from "@/lib/utils";

/**
 * The "BrokerOS" wordmark as a link back to the landing page. "/" shows the landing page to signed-out
 * visitors (see proxy.ts); pages a signed-in user sees before the app is usable (onboarding) pass "/welcome",
 * because "/" would send them straight back to where they are.
 */
export function HomeLink({ className, href = "/" }: { className?: string; href?: "/" | "/welcome" }) {
  return (
    <Link
      href={href}
      className={cn(
        "font-heading w-fit rounded-sm font-bold outline-none hover:opacity-80 focus-visible:ring-[3px] focus-visible:ring-ring/50",
        className,
      )}
    >
      BrokerOS
    </Link>
  );
}
