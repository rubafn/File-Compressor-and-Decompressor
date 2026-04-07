package application;

public class Node<T extends Comparable<T>>{
	private T data;//only for leaf nodes
	private int frequency;
	//private String code;
	//private int size;
	private Node<T> left;//only for
	private Node<T> right;//internal nodes
	
	public Node(T data,int frequency) {
		this.data= data;
		this.frequency= frequency;
	}
	public Node(int frequency,Node<T> left, Node<T> right) {
		this.data=null;
		this.frequency=frequency;
		this.left= left;
		this.right=right;
	}
	public T getData() {
		return data;
	}
	public void setData(T data) {
		this.data = data;
	}
	public int getFrequency() {
		return frequency;
	}
	public void setFrequency(int frequency) {
		this.frequency = frequency;
	}
	public Node<T> getLeft() {
		return left;
	}
	public void setLeft(Node<T> left) {
		this.left = left;
	}
	public Node<T> getRight() {
		return right;
	}
	public void setRight(Node<T> right) {
		this.right = right;
	}
	
	public boolean isLeaf() {
		return left == null && right == null;
	}
	public int compareTo(Node<T> o) {
		return this.frequency-o.frequency;
	}
}
