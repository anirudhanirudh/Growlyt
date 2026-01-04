'use client';

import Link from 'next/link';
import { motion } from 'framer-motion';
import {
  Search,
  FileText,
  Type,
  Hash,
  ArrowRight,
  CheckCircle2,
} from 'lucide-react';

import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';

const tools = [
  {
    id: 'seo-audit',
    name: 'SEO Audit',
    description: 'Analyze any webpage and get detailed SEO recommendations to improve your rankings.',
    icon: Search,
    color: 'bg-blue-500',
    features: ['On-page SEO analysis', 'Meta tag review', 'Content quality score', 'Mobile friendliness'],
    href: '/tools/seo-audit',
  },
  {
    id: 'content-grader',
    name: 'Content Grader',
    description: 'Grade your content for readability, engagement, and SEO optimization.',
    icon: FileText,
    color: 'bg-green-500',
    features: ['Readability score', 'Keyword analysis', 'Engagement metrics', 'Improvement tips'],
    href: '/tools/content-grader',
  },
  {
    id: 'headline-analyzer',
    name: 'Headline Analyzer',
    description: 'Craft headlines that drive clicks and engagement with data-driven insights.',
    icon: Type,
    color: 'bg-purple-500',
    features: ['Emotional impact score', 'Power word analysis', 'Character count optimization', 'Alternative suggestions'],
    href: '/tools/headline-analyzer',
  },
  {
    id: 'keyword-checker',
    name: 'Keyword Difficulty Checker',
    description: 'Check how hard it is to rank for any keyword and discover related opportunities.',
    icon: Hash,
    color: 'bg-amber-500',
    features: ['Difficulty score', 'Search volume estimate', 'Related keywords', 'Content suggestions'],
    href: '/tools/keyword-checker',
  },
];

const containerVariants = {
  hidden: { opacity: 0 },
  visible: {
    opacity: 1,
    transition: {
      staggerChildren: 0.1,
    },
  },
};

const itemVariants = {
  hidden: { opacity: 0, y: 20 },
  visible: { opacity: 1, y: 0 },
};

export default function FreeToolsPage() {
  return (
    <div>
      {/* Header */}
      <div className="mb-8">
        <h1 className="text-3xl font-bold tracking-tight">Free SEO Tools</h1>
        <p className="text-muted-foreground mt-2">
          Professional-grade SEO analysis tools to help you improve your content and rankings.
        </p>
      </div>

      {/* Tools Grid */}
      <motion.div
        variants={containerVariants}
        initial="hidden"
        animate="visible"
        className="grid grid-cols-1 md:grid-cols-2 gap-6"
      >
        {tools.map((tool) => (
          <motion.div key={tool.id} variants={itemVariants}>
            <Link href={tool.href}>
              <Card className="h-full transition-all duration-300 hover:shadow-lg hover:border-primary/50 cursor-pointer group">
                <CardHeader>
                  <div className="flex items-start justify-between">
                    <div className={`p-3 rounded-xl ${tool.color} text-white`}>
                      <tool.icon className="h-6 w-6" />
                    </div>
                    <ArrowRight className="h-5 w-5 text-muted-foreground group-hover:text-primary group-hover:translate-x-1 transition-all" />
                  </div>
                  <CardTitle className="mt-4">{tool.name}</CardTitle>
                  <CardDescription>{tool.description}</CardDescription>
                </CardHeader>
                <CardContent>
                  <ul className="space-y-2">
                    {tool.features.map((feature, index) => (
                      <li key={index} className="flex items-center gap-2 text-sm text-muted-foreground">
                        <CheckCircle2 className="h-4 w-4 text-green-500" />
                        {feature}
                      </li>
                    ))}
                  </ul>
                </CardContent>
              </Card>
            </Link>
          </motion.div>
        ))}
      </motion.div>
    </div>
  );
}
