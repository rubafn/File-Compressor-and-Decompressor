package application;

public class PriorityQueue<T extends Comparable<T>>{
//implemented using a min heap
	private Node<T>[] heap;
	private int size;
	
	public PriorityQueue(int capacity) {
		heap = new Node[capacity];
		size = 0;
	}
	public boolean isEmpty() {
		return size==0;
	}
	public int size() {
		return size;
	}
	public void insert(Node<T> node) {
        if (size == heap.length) {
            throw new IllegalStateException("Heap is full");
        }

        heap[size] = node;  
        int current = size;
        size++;

        // bubble up
        while (current > 0) {

            int parent = (current - 1) / 2;

            if (heap[parent].getFrequency() <= heap[current].getFrequency()) {
                break;  // heap ordered correctly
            }

            //swap
            Node<T> temp = heap[parent];
            heap[parent] = heap[current];
            heap[current] = temp;

            current = parent; 
        }
    }
	public Node<T> deleteMin() {
		if (size == 0) {
			return null;
	    }

	    Node<T> min = heap[0];
	    heap[0] = heap[size - 1];
	    size--;

	    heapify(0);
	    return min;
	}
	private void heapify(int i) {
		int left = 2 * i + 1;
        int right = 2 * i + 2;
        int smallest = i;
        
        if (left < size && heap[left].getFrequency() < heap[smallest].getFrequency()) {
            smallest = left;
        }
        if (right < size && heap[right].getFrequency() < heap[smallest].getFrequency()) {
            smallest = right;
        }

        if (smallest != i) {
        	// swap heap[i] and heap[smallest]
            Node<T> temp = heap[i];
            heap[i] = heap[smallest];
            heap[smallest] = temp;
            heapify(smallest);
        }
    }

	public Node<T> peek() {
		return heap[0];
	}
	
	

}
