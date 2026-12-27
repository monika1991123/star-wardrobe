package cn.star.pair;
import android.content.*;
import android.database.*;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import java.io.*;

public class ApkProvider extends ContentProvider {
 static final Uri URI=Uri.parse("content://cn.star.pair.apk/Star.apk");
 static File file(Context c){return new File(c.getCacheDir(),"Star.apk");}
 public boolean onCreate(){return true;}
 public String getType(Uri uri){return "application/vnd.android.package-archive";}
 public ParcelFileDescriptor openFile(Uri uri,String mode)throws FileNotFoundException{
  if(!URI.equals(uri)||!"r".equals(mode))throw new FileNotFoundException();
  return ParcelFileDescriptor.open(file(getContext()),ParcelFileDescriptor.MODE_READ_ONLY);
 }
 public Cursor query(Uri uri,String[] projection,String selection,String[] args,String sort){
  MatrixCursor c=new MatrixCursor(new String[]{"_display_name","_size"});
  c.addRow(new Object[]{"Star.apk",file(getContext()).length()});return c;
 }
 public Uri insert(Uri u,ContentValues v){throw new UnsupportedOperationException();}
 public int update(Uri u,ContentValues v,String s,String[] a){throw new UnsupportedOperationException();}
 public int delete(Uri u,String s,String[] a){throw new UnsupportedOperationException();}
}
