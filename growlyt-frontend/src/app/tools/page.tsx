'use client';

import Link from 'next/link';
import { motion } from 'framer-motion';
import {
  Search,
  FileText,
  Type,
  Hash,
  ArrowRight,
  Sparkles,
  CheckCircle2,
  Zap,
} from 'lucide-react';

import { Button } from '@/components/ui/button';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Badge } from '@/components/ui/badge';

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
    <div className="min-h-screen">
      {/* Header */}
      <header className="border-b bg-background/95 backdrop-blur supports-[backdrop-filter]:bg-background/60">
        <div className="container flex h-16 items-center justify-between px-4 md:px-8">
          <Link href="/" className="flex items-center gap-2">
            <Sparkles className="h-6 w-6 text-primary" />
            <span className="font-bold text-xl">Growlyt</span>
          </Link>
          <div className="flex items-center gap-4">
            <Link href="/login">
              <Button variant="ghost">Log in</Button>
            </Link>
            <Link href="/signup">
              <Button>Start Free Trial</Button>
            </Link>
          </div>
        </div>
      </header>

      {/* Hero Section */}
      <section className="py-20 px-4 md:px-8">
        <div className="container max-w-5xl mx-auto text-center">
          <motion.div
            initial={{ opacity: 0, y: 20 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ duration: 0.5 }}
          >
            <Badge variant="secondary" className="mb-4">
              <Zap className="h-3 w-3 mr-1" />
              100% Free - No Signup Required
            </Badge>
            <h1 className="text-4xl md:text-5xl font-bold tracking-tight mb-6">
              Free SEO Tools to
              <span className="text-primary"> Supercharge </span>
              Your Content
            </h1>
            <p className="text-xl text-muted-foreground max-w-2xl mx-auto">
              Professional-grade SEO analysis tools used by thousands of marketers.
              Get instant insights to improve your content and rankings.
            </p>
          </motion.div>
        </div>
      </section>

      {/* Tools Grid */}
      <section className="py-12 px-4 md:px-8">
        <div className="container max-w-6xl mx-auto">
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
      </section>

      {/* CTA Section */}
      <section className="py-20 px-4 md:px-8 bg-primary/5">
        <div className="container max-w-3xl mx-auto text-center">
          <motion.div
            initial={{ opacity: 0, y: 20 }}
            whileInView={{ opacity: 1, y: 0 }}
            viewport={{ once: true }}
          >
            <h2 className="text-3xl font-bold mb-4">
              Ready for More Powerful SEO Tools?
            </h2>
            <p className="text-lg text-muted-foreground mb-8">
              Unlock advanced features like AI content generation, competitor analysis,
              and automatic content optimization with Growlyt.
            </p>
            <div className="flex flex-col sm:flex-row items-center justify-center gap-4">
              <Link href="/signup">
                <Button size="lg" className="w-full sm:w-auto">
                  Start Free Trial
                  <ArrowRight className="h-4 w-4 ml-2" />
                </Button>
              </Link>
              <Link href="/demo">
                <Button size="lg" variant="outline" className="w-full sm:w-auto">
                  Watch Demo
                </Button>
              </Link>
            </div>
            <p className="text-sm text-muted-foreground mt-4">
              No credit card required. 14-day free trial.
            </p>
          </motion.div>
        </div>
      </section>

      {/* Footer */}
      <footer className="border-t py-8 px-4 md:px-8">
        <div className="container max-w-6xl mx-auto flex flex-col md:flex-row items-center justify-between gap-4">
          <div className="flex items-center gap-2">
            <Sparkles className="h-5 w-5 text-primary" />
            <span className="font-semibold">Growlyt</span>
          </div>
          <p className="text-sm text-muted-foreground">
            &copy; {new Date().getFullYear()} Growlyt. All rights reserved.
          </p>
          <div className="flex items-center gap-6 text-sm text-muted-foreground">
            <Link href="/privacy" className="hover:text-primary transition-colors">Privacy</Link>
            <Link href="/terms" className="hover:text-primary transition-colors">Terms</Link>
            <Link href="/contact" className="hover:text-primary transition-colors">Contact</Link>
          </div>
        </div>
      </footer>
    </div>
  );
}
