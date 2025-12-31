'use client';

import { useState } from 'react';
import { motion } from 'framer-motion';
import {
  HelpCircle,
  Book,
  MessageCircle,
  Mail,
  Phone,
  ExternalLink,
  ChevronDown,
  ChevronUp,
  Search,
  FileText,
  Video,
  Zap,
  Shield,
  CreditCard,
  Users,
  Settings,
} from 'lucide-react';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { cn } from '@/lib/utils';

interface FAQItem {
  question: string;
  answer: string;
  category: string;
}

const faqs: FAQItem[] = [
  {
    category: 'Getting Started',
    question: 'How do I create my first website?',
    answer: 'Navigate to the Websites section and click "Create Website". Follow the step-by-step wizard to set up your website with our AI-powered builder. You can choose from templates or start from scratch.',
  },
  {
    category: 'Getting Started',
    question: 'How does the AI content generation work?',
    answer: 'Our AI analyzes your business profile, target audience, and industry to generate relevant, SEO-optimized content. Simply provide a topic or keywords, and the AI will create articles, blog posts, and marketing copy tailored to your brand voice.',
  },
  {
    category: 'SEO',
    question: 'How can I improve my website SEO score?',
    answer: 'Check the SEO section for detailed recommendations. Focus on optimizing meta titles, descriptions, header tags, and image alt texts. Our AI provides actionable suggestions to improve your rankings.',
  },
  {
    category: 'SEO',
    question: 'What is the keyword tracking feature?',
    answer: 'Keyword tracking monitors your website rankings for specific keywords across search engines. You can track unlimited keywords, view historical data, and get alerts when rankings change significantly.',
  },
  {
    category: 'Leads',
    question: 'How do I capture leads from my website?',
    answer: 'Use our form builder to create contact forms, newsletter signups, or lead magnets. All submissions are automatically captured in the Leads section where you can manage, score, and export them.',
  },
  {
    category: 'Billing',
    question: 'How do I upgrade my plan?',
    answer: 'Go to Settings > Billing to view available plans and upgrade. You can change plans anytime, and billing is prorated for the remainder of your billing cycle.',
  },
  {
    category: 'Billing',
    question: 'What payment methods do you accept?',
    answer: 'We accept all major credit cards (Visa, MasterCard, American Express), PayPal, and bank transfers for annual plans. All payments are processed securely.',
  },
  {
    category: 'Account',
    question: 'How do I add team members?',
    answer: 'Navigate to Settings > Team to invite team members. You can assign different roles (Admin, Editor, Viewer) with specific permissions for each member.',
  },
];

const categories = [
  { name: 'Getting Started', icon: Zap },
  { name: 'SEO', icon: Search },
  { name: 'Leads', icon: Users },
  { name: 'Billing', icon: CreditCard },
  { name: 'Account', icon: Settings },
  { name: 'Security', icon: Shield },
];

const resources = [
  {
    title: 'Documentation',
    description: 'Comprehensive guides and API references',
    icon: Book,
    href: '#',
  },
  {
    title: 'Video Tutorials',
    description: 'Step-by-step video walkthroughs',
    icon: Video,
    href: '#',
  },
  {
    title: 'Blog',
    description: 'Tips, updates, and best practices',
    icon: FileText,
    href: '#',
  },
];

function FAQAccordion({ faq, isOpen, onToggle }: { faq: FAQItem; isOpen: boolean; onToggle: () => void }) {
  return (
    <div className="border-b last:border-b-0">
      <button
        onClick={onToggle}
        className="flex w-full items-center justify-between py-4 text-left hover:bg-muted/50 px-4 -mx-4 rounded-lg transition-colors"
      >
        <span className="font-medium pr-4">{faq.question}</span>
        {isOpen ? (
          <ChevronUp className="h-5 w-5 text-muted-foreground flex-shrink-0" />
        ) : (
          <ChevronDown className="h-5 w-5 text-muted-foreground flex-shrink-0" />
        )}
      </button>
      {isOpen && (
        <motion.div
          initial={{ height: 0, opacity: 0 }}
          animate={{ height: 'auto', opacity: 1 }}
          exit={{ height: 0, opacity: 0 }}
          transition={{ duration: 0.2 }}
          className="pb-4 text-muted-foreground"
        >
          {faq.answer}
        </motion.div>
      )}
    </div>
  );
}

export default function HelpPage() {
  const [searchQuery, setSearchQuery] = useState('');
  const [selectedCategory, setSelectedCategory] = useState<string | null>(null);
  const [openFAQ, setOpenFAQ] = useState<number | null>(null);

  const filteredFAQs = faqs.filter((faq) => {
    const matchesSearch =
      searchQuery === '' ||
      faq.question.toLowerCase().includes(searchQuery.toLowerCase()) ||
      faq.answer.toLowerCase().includes(searchQuery.toLowerCase());
    const matchesCategory = selectedCategory === null || faq.category === selectedCategory;
    return matchesSearch && matchesCategory;
  });

  return (
    <div className="space-y-8">
      {/* Header */}
      <div>
        <h1 className="text-3xl font-bold tracking-tight">Help & Support</h1>
        <p className="text-muted-foreground mt-2">
          Find answers, browse resources, or contact our support team
        </p>
      </div>

      {/* Search */}
      <Card>
        <CardContent className="pt-6">
          <div className="relative max-w-xl mx-auto">
            <Search className="absolute left-3 top-1/2 h-5 w-5 -translate-y-1/2 text-muted-foreground" />
            <Input
              placeholder="Search for help..."
              value={searchQuery}
              onChange={(e) => setSearchQuery(e.target.value)}
              className="pl-10 h-12 text-lg"
            />
          </div>
        </CardContent>
      </Card>

      {/* Quick Links */}
      <div className="grid gap-4 md:grid-cols-3">
        {resources.map((resource) => (
          <Card key={resource.title} className="hover:shadow-md transition-shadow cursor-pointer">
            <CardHeader className="flex flex-row items-center gap-4">
              <div className="p-2 bg-primary/10 rounded-lg">
                <resource.icon className="h-6 w-6 text-primary" />
              </div>
              <div>
                <CardTitle className="text-lg">{resource.title}</CardTitle>
                <CardDescription>{resource.description}</CardDescription>
              </div>
            </CardHeader>
          </Card>
        ))}
      </div>

      {/* FAQ Section */}
      <div className="grid gap-6 lg:grid-cols-4">
        {/* Categories */}
        <Card className="lg:col-span-1 h-fit">
          <CardHeader>
            <CardTitle className="text-lg">Categories</CardTitle>
          </CardHeader>
          <CardContent className="space-y-1">
            <button
              onClick={() => setSelectedCategory(null)}
              className={cn(
                'w-full text-left px-3 py-2 rounded-lg transition-colors',
                selectedCategory === null ? 'bg-primary text-primary-foreground' : 'hover:bg-muted'
              )}
            >
              All Topics
            </button>
            {categories.map((category) => (
              <button
                key={category.name}
                onClick={() => setSelectedCategory(category.name)}
                className={cn(
                  'w-full text-left px-3 py-2 rounded-lg transition-colors flex items-center gap-2',
                  selectedCategory === category.name
                    ? 'bg-primary text-primary-foreground'
                    : 'hover:bg-muted'
                )}
              >
                <category.icon className="h-4 w-4" />
                {category.name}
              </button>
            ))}
          </CardContent>
        </Card>

        {/* FAQ List */}
        <Card className="lg:col-span-3">
          <CardHeader>
            <CardTitle>Frequently Asked Questions</CardTitle>
            <CardDescription>
              {filteredFAQs.length} {filteredFAQs.length === 1 ? 'result' : 'results'} found
            </CardDescription>
          </CardHeader>
          <CardContent>
            {filteredFAQs.length > 0 ? (
              <div className="divide-y">
                {filteredFAQs.map((faq, index) => (
                  <FAQAccordion
                    key={index}
                    faq={faq}
                    isOpen={openFAQ === index}
                    onToggle={() => setOpenFAQ(openFAQ === index ? null : index)}
                  />
                ))}
              </div>
            ) : (
              <div className="text-center py-8 text-muted-foreground">
                <HelpCircle className="h-12 w-12 mx-auto mb-4 opacity-50" />
                <p>No results found for your search.</p>
                <p className="text-sm mt-1">Try different keywords or browse categories.</p>
              </div>
            )}
          </CardContent>
        </Card>
      </div>

      {/* Contact Support */}
      <Card>
        <CardHeader>
          <CardTitle>Still need help?</CardTitle>
          <CardDescription>Our support team is here to assist you</CardDescription>
        </CardHeader>
        <CardContent>
          <div className="grid gap-4 md:grid-cols-3">
            <div className="flex items-center gap-4 p-4 border rounded-lg">
              <div className="p-3 bg-blue-100 dark:bg-blue-900/30 rounded-full">
                <MessageCircle className="h-6 w-6 text-blue-600 dark:text-blue-400" />
              </div>
              <div>
                <h3 className="font-medium">Live Chat</h3>
                <p className="text-sm text-muted-foreground">Available 24/7</p>
              </div>
            </div>
            <div className="flex items-center gap-4 p-4 border rounded-lg">
              <div className="p-3 bg-green-100 dark:bg-green-900/30 rounded-full">
                <Mail className="h-6 w-6 text-green-600 dark:text-green-400" />
              </div>
              <div>
                <h3 className="font-medium">Email Support</h3>
                <p className="text-sm text-muted-foreground">support@growlyt.com</p>
              </div>
            </div>
            <div className="flex items-center gap-4 p-4 border rounded-lg">
              <div className="p-3 bg-purple-100 dark:bg-purple-900/30 rounded-full">
                <Phone className="h-6 w-6 text-purple-600 dark:text-purple-400" />
              </div>
              <div>
                <h3 className="font-medium">Phone Support</h3>
                <p className="text-sm text-muted-foreground">Mon-Fri, 9am-6pm</p>
              </div>
            </div>
          </div>
        </CardContent>
      </Card>
    </div>
  );
}
