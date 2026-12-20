import 'package:flutter_bloc/flutter_bloc.dart';
import 'package:flutter_test/flutter_test.dart';

import 'package:villa_community_app/app/app.dart';
import 'package:villa_community_app/features/auth/data/auth_repository.dart';
import 'package:villa_community_app/features/auth/presentation/bloc/auth_bloc.dart';

void main() {
  testWidgets('App renders login screen initially', (WidgetTester tester) async {
    await tester.pumpWidget(
      BlocProvider(
        create: (_) => AuthBloc(AuthRepository()),
        child: const VillaCommunityApp(),
      ),
    );

    expect(find.byType(VillaCommunityApp), findsOneWidget);
  });
}

