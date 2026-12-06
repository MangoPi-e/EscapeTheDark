public class LinkedList<T>
{
    private Node<T> Head;
    private int size;

    public Node<T> getHead(){return Head;}
    public int getSize(){return size;}

    public void add(T value)
    {
        int i = 0;
        Node<T> tmp = new Node<T>(value, Head);
        Head = tmp;
        size++;
    }

    public void addLast(T item)
    {
        Node<T> tmp = Head;
        if(Head==null){Head = new Node<T>(item);size++;return;}
        while(true)
        {
            if(tmp.next == null)
            {
                tmp.next = new Node<T>(item);
                size++;
                break;
            }
            tmp = tmp.next;
        }
    }
}

class Node<T>
{
    Node<T> next;
    T value;

    Node(T value)
    {
        this.next = null;
        this.value = value;
    }
    Node(T value, Node<T> next)
    {
        this.next = next;
        this.value = value;
    }

    public boolean is_tail()
    {
        if(this.next == null)
        {
            return true;
        }
        return false;
    }
}
