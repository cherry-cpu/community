import 'package:flutter/material.dart';
import 'package:flutter_bloc/flutter_bloc.dart';

import '../../../admin/presentation/pages/admin_users_page.dart';
import '../../../admin/presentation/pages/super_admin_page.dart';
import '../../../auth/presentation/bloc/auth_bloc.dart';
import '../../../bulk_purchase/presentation/pages/bulk_purchase_page.dart';
import '../../../communication/presentation/pages/communication_page.dart';
import '../../../complaint/presentation/pages/complaint_page.dart';
import '../../../event/presentation/pages/event_page.dart';
import '../../../finance/presentation/pages/finance_page.dart';
import '../../../marketplace/presentation/pages/marketplace_page.dart';
import '../../../marketplace/presentation/pages/vendor_portal_page.dart';
import '../../../notifications/presentation/pages/notification_page.dart';
import '../../../poll/presentation/pages/poll_page.dart';
import '../../../profile/presentation/pages/profile_page.dart';
import '../../../rewards/presentation/pages/rewards_page.dart';
import '../../../visitor/presentation/pages/visitor_page.dart';

class HomePage extends StatelessWidget {
  const HomePage({super.key});

  @override
  Widget build(BuildContext context) {
    final authState = context.watch<AuthBloc>().state;
    final role = authState.role ?? 'RESIDENT';
    final isSecurity = role == 'SECURITY';
    final isVendor = role == 'VENDOR';
    final isCommunityAdmin = role == 'COMMUNITY_ADMIN';
    final isSuperAdmin = role == 'SUPER_ADMIN';

    final cards = <({IconData icon, String title, String subtitle, Widget page})>[
      if (isSuperAdmin)
        (
          icon: Icons.admin_panel_settings_outlined,
          title: 'Super Admin',
          subtitle: 'All communities & accounts',
          page: const SuperAdminPage(),
        ),
      if (isSuperAdmin || isCommunityAdmin)
        (
          icon: Icons.manage_accounts_outlined,
          title: 'Manage people',
          subtitle: 'Create, update, enable/disable',
          page: const AdminUsersPage(),
        ),
      if (isVendor) ...[
        (
          icon: Icons.store_mall_directory_outlined,
          title: 'Vendor portal',
          subtitle: 'My vendor profile & services',
          page: const VendorPortalPage(),
        ),
        (
          icon: Icons.storefront_outlined,
          title: 'Marketplace',
          subtitle: 'My listings & catalog',
          page: const MarketplacePage(),
        ),
        (
          icon: Icons.campaign_outlined,
          title: 'Notices',
          subtitle: 'Community updates',
          page: const NotificationPage(),
        ),
      ] else if (isSecurity) ...[
        (
          icon: Icons.qr_code,
          title: 'Visitors & Parcels',
          subtitle: 'House-based entry & parcels',
          page: const VisitorPage(),
        ),
        (
          icon: Icons.report_problem_outlined,
          title: 'Complaints',
          subtitle: 'Community service requests',
          page: const ComplaintPage(),
        ),
        (
          icon: Icons.emergency_outlined,
          title: 'Help and safety',
          subtitle: 'SOS alerts & providers',
          page: const CommunicationPage(),
        ),
        (
          icon: Icons.campaign_outlined,
          title: 'Notices',
          subtitle: 'Community updates',
          page: const NotificationPage(),
        ),
      ] else ...[
        (icon: Icons.campaign_outlined, title: 'Notices', subtitle: 'Community updates', page: const NotificationPage()),
        (icon: Icons.receipt_long_outlined, title: 'Payments', subtitle: 'Bills and contributions', page: const FinancePage()),
        (icon: Icons.shopping_cart_outlined, title: 'Bulk buying', subtitle: 'Create & join group buys', page: const BulkPurchasePage()),
        (icon: Icons.event_outlined, title: 'Events', subtitle: 'Upcoming activities', page: const EventPage()),
        (icon: Icons.storefront_outlined, title: 'Marketplace', subtitle: 'Buy and sell in community', page: const MarketplacePage()),
        (icon: Icons.how_to_vote_outlined, title: 'Polls', subtitle: 'Vote on community decisions', page: const PollPage()),
        (icon: Icons.qr_code, title: 'Visitors', subtitle: 'Passes and parcels', page: const VisitorPage()),
        (icon: Icons.report_problem_outlined, title: 'Complaints', subtitle: 'Track service requests', page: const ComplaintPage()),
        (icon: Icons.emergency_outlined, title: 'Help and safety', subtitle: 'SOS, providers and car pooling', page: const CommunicationPage()),
        (icon: Icons.stars_outlined, title: 'Rewards', subtitle: 'Points and redemptions', page: const RewardsPage()),
      ],
    ];

    final titleText = authState.communityName != null && authState.communityName!.isNotEmpty
        ? authState.communityName!
        : 'Community';

    return Scaffold(
      appBar: AppBar(
        title: Text('$titleText ($role)'),
        actions: [
          IconButton(
            tooltip: 'Sign out',
            onPressed: () => context.read<AuthBloc>().add(const AuthLogoutRequested()),
            icon: const Icon(Icons.logout),
          ),
          IconButton(
            tooltip: 'Profile',
            onPressed: () => Navigator.of(context).push(
              MaterialPageRoute<void>(builder: (_) => const ProfilePage()),
            ),
            icon: const Icon(Icons.person_outline),
          ),
          IconButton(
            tooltip: 'Notifications',
            onPressed: () => Navigator.of(context).push(
              MaterialPageRoute<void>(builder: (_) => const NotificationPage()),
            ),
            icon: const Icon(Icons.notifications_none),
          ),
        ],
      ),
      body: LayoutBuilder(
        builder: (context, constraints) {
          final columns = constraints.maxWidth >= 700 ? 4 : 2;
          return GridView.builder(
            padding: const EdgeInsets.all(16),
            gridDelegate: SliverGridDelegateWithFixedCrossAxisCount(
              crossAxisCount: columns,
              crossAxisSpacing: 12,
              mainAxisSpacing: 12,
              childAspectRatio: 1.25,
            ),
            itemCount: cards.length,
            itemBuilder: (context, index) {
              final card = cards[index];
              return Card(
                child: InkWell(
                  onTap: () => Navigator.of(context).push(
                    MaterialPageRoute<void>(builder: (_) => card.page),
                  ),
                  borderRadius: BorderRadius.circular(12),
                  child: Padding(
                    padding: const EdgeInsets.all(16),
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      mainAxisAlignment: MainAxisAlignment.center,
                      children: [
                        Icon(card.icon, size: 32),
                        const SizedBox(height: 12),
                        Text(card.title, style: Theme.of(context).textTheme.titleMedium),
                        Text(card.subtitle),
                      ],
                    ),
                  ),
                ),
              );
            },
          );
        },
      ),
    );
  }
}
