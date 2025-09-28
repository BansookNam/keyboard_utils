import 'package:flutter/material.dart';
import 'package:keyboard_utils_plugin/keyboard_utils.dart';
import 'package:keyboard_utils_plugin/keyboard_listener.dart'
    as keyboard_listener;
import 'keyboard_bloc.dart';

class InputPage extends StatefulWidget {
  const InputPage({super.key});

  @override
  State<InputPage> createState() => _InputPageState();
}

class _InputPageState extends State<InputPage> {
  KeyboardBloc _bloc = KeyboardBloc();

  KeyboardUtils _keyboardUtils = KeyboardUtils();

  // Soft keyboard height
  double tempKeyBoardHeight = 0;

  double tempKeyBoardToRatio = 0;

  double tempKeyBoardToTop = 0;

  double tempKeyboardToBottom = 0;

  double lastResult = 0;

  late int tempId;

  double get tempSafeBottomHeight => MediaQuery.of(context).padding.bottom;

  double get tempSafeTopHeight => MediaQuery.of(context).padding.top;

  double get devicePixelRatio => MediaQuery.of(context).devicePixelRatio;

  @override
  void initState() {
    super.initState();
    tempId = _keyboardUtils.add(
      listener: keyboard_listener.KeyboardListener(
        willHideKeyboard: () {
          tempKeyBoardHeight = 0;
          print('Soft keyboard closed');
          setState(() {});
        },
        willShowKeyboard: (result) {
          tempKeyBoardHeight = result;

          print(
            'Soft keyboard opened. willShowKeyboard tempKeyBoardHeight=$tempKeyBoardHeight',
          );
          setState(() {});
        },
      ),
    );
    _bloc.start();
  }

  @override
  void dispose() {
    _bloc.dispose();
    _keyboardUtils.unsubscribeListener(subscribingId: tempId);
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text('Keyboard Utils Sample')),
      resizeToAvoidBottomInset: false,
      body: buildSampleUsingKeyboardAwareWidget(),
      floatingActionButton: FloatingActionButton(
        onPressed: () {},
        child: Icon(Icons.add),
      ),
    );
  }

  /// Using KeyboardAware
  Widget buildSampleUsingKeyboardAwareWidget() {
    final viewInsetsBottom = MediaQuery.of(context).viewInsets.bottom;
    final viewPaddingBottom = MediaQuery.of(context).viewPadding.bottom;

    return Container(
      padding: EdgeInsets.only(bottom: MediaQuery.of(context).padding.bottom),
      child: Center(
        child: Column(
          children: <Widget>[
            Container(
              margin: const EdgeInsets.only(bottom: 30),
              child: Text(
                'Current top safe area: $tempSafeTopHeight'
                '\nCurrent bottom safe area: $tempSafeBottomHeight'
                '\nCurrent bottom inset: $viewPaddingBottom'
                '\nIs soft keyboard open: ${_keyboardUtils.isKeyboardOpen}'
                '\nSoft keyboard height: $viewInsetsBottom'
                '\nDevice pixel ratio: $devicePixelRatio'
                '\nDynamic soft keyboard height: $tempKeyBoardHeight',
              ),
            ),
            Spacer(),
            Container(
              height: 50,
              padding: EdgeInsets.symmetric(horizontal: 16),
              child: TextField(
                // keyboardType: TextInputType.number,
                decoration: InputDecoration(hintText: 'Please input'),
              ),
            ),
            Container(height: tempKeyBoardHeight),
          ],
        ),
      ),
    );
  }

  /// Using native/raw listener
  Widget buildSampleUsingRawListener() {
    return Center(
      child: Column(
        children: <Widget>[
          TextField(),
          TextField(keyboardType: TextInputType.number),
          TextField(),
          SizedBox(height: 30),
          StreamBuilder<double>(
            stream: _bloc.stream,
            builder: (BuildContext context, AsyncSnapshot<double> snapshot) {
              return Text(
                'is keyboard open: ${_bloc.keyboardUtils.isKeyboardOpen}\n'
                'Height: ${_bloc.keyboardUtils.keyboardHeight}',
              );
            },
          ),
        ],
      ),
    );
  }
}
