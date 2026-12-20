import 'package:shared_preferences/shared_preferences.dart';
import '../../../core/api/api_client.dart';
class PollRepository {
 PollRepository({ApiClient? apiClient}):_api=apiClient??ApiClient(); final ApiClient _api;
 Future<void> _restore()async{final p=await SharedPreferences.getInstance();_api.accessToken=p.getString('access_token');_api.tenantId=p.getString('tenant_id');}
 Future<List<dynamic>> list()async{await _restore();return _api.getList('/polls');}
 Future<Map<String,dynamic>> vote(String id,String option)async{await _restore();return _api.post('/polls/$id/votes',body:{'optionIds':[option]});}
}
