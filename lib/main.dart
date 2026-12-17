import 'dart:io';
import 'package:flutter/material.dart';
import 'package:flutter/services.dart';

void main() {
  runApp(MaterialApp(debugShowCheckedModeBanner: false, home: TvHome()));
}

class TvHome extends StatefulWidget {
  @override
  State<TvHome> createState() => _T();
}

class _T extends State<TvHome> {
  String status = 'كنتسنى...';
  String myIp = '';
  static const ch = MethodChannel('sawt/key');

  @override
  void initState() {
    super.initState();
    startServer();
  }

  Future<void> startServer() async {
    var ifs = await NetworkInterface.list();
    for (var i in ifs) {
      for (var a in i.addresses) {
        if (a.type == InternetAddressType.IPv4 && !a.isLoopback) myIp = a.address;
      }
    }
    var server = await ServerSocket.bind('0.0.0.0', 8888);
    setState(() { status = 'خدام\nIP: $myIp\nPort: 8888'; });
    await for (var sock in server) {
      sock.listen((data) async {
        String cmd = String.fromCharCodes(data).trim();
        setState(() { status = 'وصلني: $cmd\nIP: $myIp'; });
        try {
          await ch.invokeMethod('press', {'code': cmd});
        } catch (e) {
          setState(() { status = 'شعل Accessibility\n$e'; });
        }
      });
    }
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      backgroundColor: Colors.black,
      body: Center(
        child: Column(
          mainAxisAlignment: MainAxisAlignment.center,
          children: [
            Text('Sawt TV', style: TextStyle(color: Colors.amber, fontSize: 40, fontWeight: FontWeight.bold)),
            SizedBox(height: 20),
            Text(status, style: TextStyle(color: Colors.white, fontSize: 20), textAlign: TextAlign.center),
            SizedBox(height: 30),
            Text('1 - سير Settings > Accessibility', style: TextStyle(color: Colors.grey)),
            Text('2 - شعل Sawt TV', style: TextStyle(color: Colors.grey)),
            Text('3 - خلي هاد التطبيق محلول', style: TextStyle(color: Colors.grey)),
          ],
        ),
      ),
    );
  }
}
