package Deskstro.Ryui.encoder;

import Deskstro.Ryui.encoder.databinding.*;
import android.animation.*;
import android.app.*;
import android.app.Activity;
import android.app.DialogFragment;
import android.app.Fragment;
import android.app.FragmentManager;
import android.content.*;
import android.content.res.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.media.*;
import android.net.*;
import android.os.*;
import android.text.*;
import android.text.style.*;
import android.util.*;
import android.view.*;
import android.view.View;
import android.view.View.*;
import android.view.animation.*;
import android.webkit.*;
import android.widget.*;
import java.io.*;
import java.text.*;
import java.util.*;
import java.util.regex.*;
import org.json.*;

public class MainActivity extends Activity {
	
	private MainBinding binding;
	public String data_in;
	public String out;
	public int key_in;
	
	@Override
	protected void onCreate(Bundle _savedInstanceState) {
		super.onCreate(_savedInstanceState);
		binding = MainBinding.inflate(getLayoutInflater());
		setContentView(binding.getRoot());
		initialize(_savedInstanceState);
		initializeLogic();
	}
	
	private void initialize(Bundle _savedInstanceState) {
		
		binding.browserDataFile.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View _view) {
				android.content.Intent intent = new android.content.Intent(android.content.Intent.ACTION_OPEN_DOCUMENT);
				intent.addCategory(android.content.Intent.CATEGORY_OPENABLE);
				intent.setType("*/*");
				startActivityForResult(intent, 1002);
			}
		});
		
		binding.saveFile.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View _view) {
				String textToSave = binding.output.getText().toString();
				if (textToSave.trim().isEmpty() || textToSave.equals("TextView")) {
					SketchwareUtil.showMessage(getApplicationContext(), "Encode or decode something first!");
					return;
				}
				
				android.content.Intent intent = new android.content.Intent(android.content.Intent.ACTION_CREATE_DOCUMENT);
				intent.addCategory(android.content.Intent.CATEGORY_OPENABLE);
				intent.setType("text/plain");
				intent.putExtra(android.content.Intent.EXTRA_TITLE, "encrypted_data.txt");
				startActivityForResult(intent, 1001);
				
			}
		});
		
		binding.encodeButton.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View _view) {
				data_in = binding.dataInput.getText().toString();
				String rawKey = binding.keyInput.getText().toString().trim();
				
				if (data_in.isEmpty()) {
					SketchwareUtil.showMessage(getApplicationContext(), "Enter data first!");
					return;
				}
				if (rawKey.isEmpty()) {
					SketchwareUtil.showMessage(getApplicationContext(), "Enter a valid number key!");
					return;
				}
				
				try {
					key_in = Integer.parseInt(rawKey);
					out = com.my.newproject.encoder.encrypt(data_in, String.valueOf(key_in));
					binding.output.setText(out);
				} catch (NumberFormatException e) {
					SketchwareUtil.showMessage(getApplicationContext(), "Invalid key: numbers only (max 9 digits)!");
				} catch (Exception e) {
					SketchwareUtil.showMessage(getApplicationContext(), "Encrypt error: " + e.getMessage());
				}
			}
		});
		
		binding.decodeButton.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View _view) {
				data_in = binding.dataInput.getText().toString().trim();
				String rawKey = binding.keyInput.getText().toString().trim();
				
				if (data_in.isEmpty()) {
					SketchwareUtil.showMessage(getApplicationContext(), "Enter or browse encrypted text first!");
					return;
				}
				if (rawKey.isEmpty()) {
					SketchwareUtil.showMessage(getApplicationContext(), "Enter your key!");
					return;
				}
				
				try {
					key_in = Integer.parseInt(rawKey);
					out = com.my.newproject.encoder.decrypt(data_in, String.valueOf(key_in));
					binding.output.setText(out);
				} catch (NumberFormatException e) {
					SketchwareUtil.showMessage(getApplicationContext(), "Invalid key: numbers only!");
				} catch (Exception e) {
					SketchwareUtil.showMessage(getApplicationContext(), "Wrong key or invalid encrypted text!");
				}
			}
		});
	}
	
	private void initializeLogic() {
	}
	
	@Override
	protected void onActivityResult(int _requestCode, int _resultCode, Intent _data) {
		super.onActivityResult(_requestCode, _resultCode, _data);
		if (_requestCode == 1001 && _resultCode == RESULT_OK && _data != null) {
			android.net.Uri uri = _data.getData();
			if (uri != null) {
				try {
					String textToSave = binding.output.getText().toString();
					java.io.OutputStream os = getContentResolver().openOutputStream(uri);
					if (os != null) {
						os.write(textToSave.getBytes(java.nio.charset.StandardCharsets.UTF_8));
						os.flush();
						os.close();
						SketchwareUtil.showMessage(getApplicationContext(), "File saved successfully!");
					}
				} catch (Exception e) {
					SketchwareUtil.showMessage(getApplicationContext(), "Save error: " + e.getMessage());
				}
			}
		}
		
		//For Browse file button 
		
		if (_requestCode == 1002 && _resultCode == RESULT_OK && _data != null) {
			android.net.Uri uri = _data.getData();
			if (uri != null) {
				try {
					// 1. Read the text inside the selected .txt file
					java.io.InputStream is = getContentResolver().openInputStream(uri);
					java.io.BufferedReader reader = new java.io.BufferedReader(
					new java.io.InputStreamReader(is, java.nio.charset.StandardCharsets.UTF_8)
					);
					StringBuilder sb = new StringBuilder();
					String line;
					while ((line = reader.readLine()) != null) {
						sb.append(line).append("\n");
					}
					reader.close();
					is.close();
					
					// Put the file's encrypted text into your "Enter Text" box (trimmed)
					binding.dataInput.setText(sb.toString().trim());
					
					// 2. Show the file path / name on the "Browser Data File" button
					String filePath = uri.getPath();
					if (filePath != null) {
						binding.browserDataFile.setText("Selected: " + filePath);
					}
					
					SketchwareUtil.showMessage(getApplicationContext(), "File loaded! Enter key and tap Decode.");
				} catch (Exception e) {
					SketchwareUtil.showMessage(getApplicationContext(), "Read error: " + e.getMessage());
				}
			}
		}
		
		switch (_requestCode) {
			
			default:
			break;
		}
	}
	
}