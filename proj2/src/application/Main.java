package application;
	
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Arrays;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.stage.FileChooser.ExtensionFilter;
import javafx.scene.Scene;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;


public class Main extends Application {
	public static int[] freq;
	public static long[] codes;   
	public static int[] codesizes;
	private static TextArea area;
	private static File inputfile;
	private static File compressed;
	private static File chosenCompressed;
	private static File outputfile;
	private static String headerText;
	private static String headerinbits;
	@Override
	public void start(Stage primaryStage) {
		try {
			BorderPane root = new BorderPane();
			root.setStyle("-fx-background-color:#4c392d");
			Scene scene = new Scene(root);
			scene.getStylesheets().add(getClass().getResource("application.css").toExternalForm());
			primaryStage.setScene(scene);
			primaryStage.setMaximized(true);
			primaryStage.show();
			
			area = new TextArea();
			area.setEditable(false);
			headerText = "";
			headerinbits = "";
			
			//compression ui
			Label title1 = new Label("Compressing files");
			title1.setStyle("-fx-font-size:20px;-fx-font-weight:bold;-fx-text-fill:#9e8472;");
			Button browseC = new Button("Browse File to Compress");
			browseC.setStyle("-fx-cursor: hand;-fx-background-radius: 50;-fx-font-size:18px;-fx-background-color:#9e8472;");
			Button stats = new Button("Statistics");
			stats.setStyle("-fx-cursor: hand;-fx-background-radius: 50;-fx-font-size:18px;-fx-background-color:#9e8472;");
			Button infoC = new Button("Compress Info");
			infoC.setStyle("-fx-cursor: hand;-fx-background-radius: 50;-fx-font-size:18px;-fx-background-color:#9e8472;");
			Button header = new Button("Show Header");
			header.setStyle("-fx-cursor: hand;-fx-background-radius: 50;-fx-font-size:18px;-fx-background-color:#9e8472;");
			
			VBox compression = new VBox();
			compression.setSpacing(50);
			compression.setAlignment(Pos.CENTER);
			compression.setPadding(new Insets(30));
			compression.getChildren().addAll(title1,browseC,stats,infoC,header);
			
			//decompressing ui
			Button browseD = new Button("Browse File to Decompress");
			browseD.setStyle("-fx-cursor: hand;-fx-background-radius: 50;-fx-font-size:18px;-fx-background-color:#9e8472;");
			Label title2 = new Label("Decompressing files");
			title2.setStyle("-fx-font-size:20px;-fx-font-weight:bold;-fx-text-fill:#9e8472;");
			Button infoD = new Button("Decompression info");
			infoD.setStyle("-fx-cursor: hand;-fx-background-radius: 50;-fx-font-size:18px;-fx-background-color:#9e8472;");
			Button close = new Button("Exit");
			close.setStyle("-fx-cursor: hand;-fx-background-radius: 50;-fx-font-size:18px;-fx-background-color:#9e8472;");
			
			VBox decompression = new VBox();
			decompression.setSpacing(50);
			decompression.setAlignment(Pos.CENTER);
			decompression.setPadding(new Insets(30));
			decompression.getChildren().addAll(title2,browseD,infoD,close);
			
			//adding to root
			Label title = new Label("-----Files Compressor/Decompressor-----");
			title.setStyle("-fx-font-size:30px;-fx-font-weight:bold;-fx-text-fill:#9e8472;");
			root.setPadding(new Insets(20));
			root.setAlignment(title, Pos.TOP_CENTER);
			root.setTop(title);
			root.setLeft(compression);
			root.setRight(decompression);
			root.setCenter(area);
			
			//actions handling
			browseC.setOnAction(e->{
				try {
					FileChooser filechooser = new FileChooser();
					filechooser.setTitle("Open File");//title of the file chooser
					filechooser.getExtensionFilters().add(new ExtensionFilter("All Files","*.*"));
					filechooser.getExtensionFilters().remove(new ExtensionFilter("HUFF Files (*.huff)", "*.huff"));
					inputfile = filechooser.showOpenDialog(primaryStage);
					if(inputfile!=null) {
						if(inputfile.getName().substring(inputfile.getName().lastIndexOf(".")).equals(".huff")) {
							AlertClass.alert(AlertType.ERROR, "Error", "Can't compress a compressed file, choose another");
						}else {
							String filename = inputfile.getAbsolutePath();
							compressed = new File(filename.substring(0, filename.lastIndexOf('.')) + ".huff");
							compress(inputfile,compressed);//maybe i can remove the parameters
							AlertClass.alert(AlertType.INFORMATION, "Compressed!", "File Compressed Successfully");
						}
					}
					
				}catch(Exception ex) {
					AlertClass.alert(AlertType.ERROR, "Exception", ex.getMessage());
				}
			});
			stats.setOnAction(e -> {
			    if (compressed!= null && codes.length > 0) {
			        area.clear();
			        area.setStyle("-fx-font-family: 'Consolas'; -fx-font-size: 12");
			        area.appendText("ASCII    |     Frequency     |       Code        |   size(bits)\n");

			        for (int i = 0; i < 256; i++) {
			            if (freq[i] > 0) {
			                area.appendText(String.format("  %6d |", i));
			                area.appendText(String.format("   %15d |", freq[i]));

			                StringBuilder bits = new StringBuilder();
			                int l = codesizes[i];
			                long code = codes[i];

			                for (int bit = l - 1; bit >= 0; bit--) {
			                    bits.append(((code >> bit) & 1) == 1 ? '1' : '0');
			                }

			                area.appendText(String.format("     %12s |", bits.toString()));
			                area.appendText(String.format("   %10d\n", l));
			            }
			        }

			    } else {
			        AlertClass.alert(AlertType.ERROR, "Empty!", "No table to show, compress a file first");
			    }
			});

			infoC.setOnAction(e ->{
				area.clear();
				area.setStyle("-fx-font-size:20px");
				if(inputfile != null&& compressed != null) {
					double ratio = (double) compressed.length() / inputfile.length();
					double compratio = (1 - ratio) * 100;
					area.setText("Compression Info:\n");
					area.appendText("file type: "+inputfile.getName().substring(inputfile.getName().lastIndexOf("."))+"\n");
					area.appendText("Original File size: "+inputfile.length()+"\n");
					area.appendText("Compressed File size: "+compressed.length()+"\n");
					area.appendText(String.format("Compression: %.2f%%", compratio));
				}else {
					AlertClass.alert(AlertType.ERROR, "Empty!", "Compress a file first");
				}
			});
			header.setOnAction(e ->{
				if(compressed!= null) {
					area.clear();
					area.setStyle("-fx-font-size:14px");
					area.appendText("-----Exact header:\n");
					area.appendText(headerinbits);
					area.appendText("-----Readable header:\n");
					area.appendText(headerText);
				}else {
					AlertClass.alert(AlertType.ERROR, "Empty!", "Compress a file first");
				}
			});
			
			browseD.setOnAction(e->{
				try {
					FileChooser filechooser = new FileChooser();
					filechooser.setTitle("Open File");//title of the file chooser
					filechooser.getExtensionFilters().add(new ExtensionFilter("HUFF Files (*.huff)", "*.huff"));
					chosenCompressed= filechooser.showOpenDialog(primaryStage);
					if(chosenCompressed!=null) {
						decompress(chosenCompressed);
						AlertClass.alert(AlertType.INFORMATION, "Decompressed!", "File decompressed Successfully");
					}
					
				}catch(Exception ex) {
					AlertClass.alert(AlertType.ERROR, "Exception", ex.getMessage());
				}
			});
			infoD.setOnAction(e->{
				area.clear();
				area.setStyle("-fx-font-size:20px");
				if(outputfile != null&& chosenCompressed != null) {
					area.setText("Decompression Info:\n");
					area.appendText("file type: "+outputfile.getName().substring(outputfile.getName().lastIndexOf("."))+"\n");
					area.appendText("Output File size: "+outputfile.length()+"\n");
					area.appendText("Compressed File size: "+chosenCompressed.length()+"\n");
				}else {
					AlertClass.alert(AlertType.ERROR, "Empty!", "Decompress a file first");
				}
			});
			close.setOnAction(e->{
				System.exit(0);
			});
			
			
		} catch(Exception e) {
			e.printStackTrace();
		}
	}
	
	public static Node<Byte> HuffmanTree() {
		//build the map
		PriorityQueue<Byte> pq = new PriorityQueue<>(256);
		for(int i=0;i<256;i++) {
			if(freq[i]>0) {
				pq.insert(new Node<>((byte)i,freq[i]));
			}
		}
		while (pq.size() > 1) {
	        Node<Byte> a = pq.deleteMin();
	        Node<Byte> b = pq.deleteMin();

	        Node<Byte> combined = new Node<>(a.getFrequency() + b.getFrequency(), a, b);
	        pq.insert(combined);
	    }
		return pq.deleteMin();
	}
	
	public static void createCodes(Node<Byte> root, long code, int length) {
	    if (root == null) return;

	    if (root.getLeft() == null && root.getRight() == null) {
	        codes[root.getData() & 0xFF] = code;//to turn it from byte to unsigned int 
	        codesizes[root.getData() & 0xFF] = length;
	        return;
	    }

	    createCodes(root.getLeft(), code << 1, length + 1);//when we go left we shift by one bit and add 0
	    createCodes(root.getRight(), (code << 1) | 1, length + 1);//when we go right we shift left by one bit and add 1 to the code
	}
	public static void compress(File inputfile, File outputfile) throws Exception{
		//reset
	    freq = new int[256];
	    codes = new long[256];
	    codesizes = new int[256];
	    headerText = "";
	    headerinbits = "";
	    
	    
	   //find frequencies
		BufferedInputStream input = new BufferedInputStream(new FileInputStream(inputfile));
		byte[] chunk = new byte[1024];
	    int currbytes = input.read(chunk);
	    while (currbytes != -1) {
	    	for(int i = 0;i<currbytes;i++) {
	    		int b = chunk[i] & 0xFF;
	    		freq[b]++;
	    	}
		    currbytes = input.read(chunk);
	    }
	    input.close();
	    
		    
		//generate codes
		Node<Byte> root = HuffmanTree();
		createCodes(root,0,0);//start with an empty code from the root
		
		
		//create header (file extension,header size, data size, code)
		String ext = inputfile.getName().substring(inputfile.getName().lastIndexOf("."));
		byte[] extbytes = ext.getBytes();
		BufferedOutputStream output = new BufferedOutputStream(new FileOutputStream(outputfile));
		
		//1- write extention length and ext
	    output.write(extbytes.length); // 1 byte for extension length
	    output.write(extbytes); // extension bytes
	    headerText += extbytes.length+"\n";
	    headerText += ext+"\n";
	    headerinbits += String.format("%8s",Integer.toBinaryString(extbytes.length)).replace(' ', '0') + "\n";

	    StringBuilder extbits = new StringBuilder();
	    for (byte b : extbytes) {
	        for (int i = 7; i >= 0; i--) {
	            extbits.append((b >> i) & 1);
	        }
	        extbits.append(' ');
	    }

	    headerinbits += extbits.toString()+"\n";
		    
	    //calculating header size
	    int headerSize= 1+ extbytes.length;//1 byte for file extention length
		    
	    //2- write header size and data size
		    
	    //calculate codes size 
	    int codestablesize = 0;
	    for (int i = 0; i < 256; i++) {
	        if (codesizes[i] > 0) {
	            int size = codesizes[i];
	            codestablesize+=2;//1 byte for byte index, 1 byte for code size(int)
	            int numbytes = (size + 7) / 8;
	            codestablesize+= numbytes;
	        }
	    }
	    //calculate data size (frequency*code size)
	    long datasize = 0;
	    for(int i=0;i<256;i++) {
	    	datasize+= (long)freq[i]*codesizes[i];
	    }
	    
	    //add data size,header size, code table size to the header size
	    headerSize+= codestablesize+2+4;//2 bytes for the header size,4 bytes for data size
	    
	    //3-writing the header size and data size
	    output.write((headerSize >> 8) & 0xFF);
	    output.write(headerSize & 0xFF);
	    headerText += headerSize + "\n";
	    headerinbits += String.format("%16s",Integer.toBinaryString(headerSize)).replace(' ', '0') + "\n";
	    
	    output.write((int) ((datasize >> 24) & 0xFF));
	    output.write((int) (datasize >> 16) & 0xFF);
	    output.write((int) (datasize >> 8) & 0xFF);
	    output.write((int) datasize & 0xFF);
	    headerText += datasize + "\n";
	   

	    headerinbits += String.format("%32s",Long.toBinaryString(datasize)).replace(' ', '0') + "\n";
	    
	    //4- writing code table (bytenumber,code size, code)
	    for (int i = 0; i < 256; i++) {
	        if (codesizes[i] > 0) {
	        	int size = codesizes[i];
	        	if(size == 0) {
	        		continue;
	        	}
	            long code = codes[i];
	            output.write(i);
	            output.write(size);
	            
	            //make the code to a text of 0 and 1(for displaying the header)
	            StringBuilder codebits = new StringBuilder();
	            for (int bit = size - 1; bit >= 0; bit--) {
	                codebits.append(((code >> bit) & 1));
	            }
	            
	            headerText += String.format("%5d  %4d   %s\n", i, size, codebits);
	            headerinbits += String.format("%8s",Integer.toBinaryString(i)).replace(' ', '0') + " ";
	            headerinbits += String.format("%8s",Integer.toBinaryString(size)).replace(' ', '0') + " ";
	            headerinbits += codebits + "\n";

	            int numbytes = (size + 7) / 8;
	            for (int j = numbytes - 1; j >= 0; j--) {
	            	int bt = (int)((code >> (j * 8)) & 0xFF);
	            	output.write(bt);
	            }
	        }
	    }
	    
	    

	    //encode data
	    input = new BufferedInputStream(new FileInputStream(inputfile));
	    int currentByte = 0;
	    int bits = 0;
	    chunk = new byte[1024];
	    int bytesRead;

	    while ((bytesRead = input.read(chunk)) != -1) {
	        for (int i = 0; i < bytesRead; i++) {
	            int symbol = chunk[i] & 0xFF;//get symbol we have
	            long code = codes[symbol];//get it's corresponding code
	            int codesize = codesizes[symbol];//get it's size

	            for (int bitIndex = codesize - 1; bitIndex >= 0; bitIndex--) { // MSB to LSB
	                int currbit = (int)((code >> bitIndex)&1);
	            	currentByte = (currentByte << 1) | currbit;//get code bit by bit while shifting left the current byte (add the code to make one byte)
	                bits++;
	                if (bits == 8) {
	                    output.write(currentByte);
	                    currentByte = 0;
	                    bits = 0;
	                }
	            }
	        }
	    }

	    // Write remaining bits for the file if there is
	    if (bits > 0) {
	        currentByte <<= (8 - bits); //continue with zeros to write a whole byte
	        output.write(currentByte);
	    }

	    input.close();
	    output.close();
	}
	public static void decompress(File compressedFile) throws Exception {
	    BufferedInputStream input = new BufferedInputStream(new FileInputStream(compressedFile));

	    //reading extension
	    int extLen = input.read();
	    byte[] extBytes = new byte[extLen];
	    input.read(extBytes);
	    String ext = new String(extBytes);

	    //create output decompressed file
	    String name = compressedFile.getAbsolutePath();
	    name = name.substring(0, name.lastIndexOf(".")) + "_de" + ext;
	    outputfile = new File(name);

	    //read header
	    //get header size
	    int headerSize =(input.read() << 8) | input.read();
	    //get data size
	    long dataSize =((long) input.read() << 24) |((long) input.read() << 16) |((long) input.read() << 8)  |(long) input.read();

	    //reading codes
	    //creating codes tree s
	    Node<Byte> root = new Node<>((byte) 0, 0);
	    
	    int bytesRead = 1 + extLen + 2 + 4;//we now read 1 for extlength, ext, header size, and data size
	    //reading rest of header
	    while (bytesRead < headerSize) {
	        int symbol = input.read();//the byte number
	        int length = input.read();//the code size
	        bytesRead += 2;
	        int numBytes = (length + 7) / 8;//how many bytes for the code
	        long code = 0;

	        for (int i = 0; i < numBytes; i++) {//read bytes of the code
	            code = (code << 8) | input.read();//shift the code by 8 bits, and add next 8 bits to the code
	        }

	        bytesRead += numBytes;//keepn updating the bytes read

	        //insert bytes into tree from the code 
	        Node<Byte> curr = root;
	        for (int bit = length - 1; bit >= 0; bit--) {//read code bit by bit from msb to lsb
	            int currbit = (int) ((code >> bit) & 1);//trace code from header and walk with the tree and set the data(shift left and get the last bit)

	            if (currbit == 0) {//if 0, go left
	                if (curr.getLeft() == null){//if no left, set left (or get left)
	                    curr.setLeft(new Node<>((byte) 0, 0));
	                }
	                curr = curr.getLeft();
	            } else {//if 1, go right
	                if (curr.getRight() == null) {//if no right, set right (get right)
	                    curr.setRight(new Node<>((byte) 0, 0));
	                }
	                curr = curr.getRight();
	            }
	        }
	        curr.setData((byte) symbol);//for the node we reached, set it's symbol to the symbol we had
	    }

	    //decoding the file
	    BufferedOutputStream output = new BufferedOutputStream(new FileOutputStream(outputfile));
	    //reading the data
	    Node<Byte> curr = root;
	    long bitsRead = 0;
	    
	    while (bitsRead < dataSize) {
	        int currbyte = input.read();

	        for (int i = 7; i >= 0 && bitsRead < dataSize; i--) {//go through the byte from msb to lsb
	            int bit = (currbyte >> i) & 1;//shift right by i bits and get the last bit

	            if (bit == 0) {
	            	curr = curr.getLeft();//walk with the code and the tree
	            }else {
	            	curr = curr.getRight();
	            }

	            if (curr.getLeft() == null && curr.getRight() == null) {//if we reached the node desired write the symbol
	                output.write(curr.getData());
	                curr = root;//go back to tree head
	            }
	            bitsRead++;//update the bits we read
	        }
	    }

	    input.close();
	    output.close();
	}


	public static void main(String[] args) {
		launch(args);
	}
}
