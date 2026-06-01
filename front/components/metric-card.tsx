import { LucideIcon } from "lucide-react";
import { Card, CardContent } from "./ui/card";

type MetricCardProps = {
  title: string;
  value: string;
  helper: string;
  icon: LucideIcon;
};

export function MetricCard({ title, value, helper, icon: Icon }: MetricCardProps) {
  return (
    <Card>
      <CardContent className="flex items-center justify-between">
        <div>
          <p className="text-sm text-slate-500">{title}</p>
          <strong className="mt-2 block text-2xl font-semibold text-slate-950">{value}</strong>
          <span className="mt-1 block text-xs text-slate-500">{helper}</span>
        </div>
        <div className="flex h-11 w-11 items-center justify-center rounded-md bg-blue-50 text-primary">
          <Icon className="h-5 w-5" />
        </div>
      </CardContent>
    </Card>
  );
}
