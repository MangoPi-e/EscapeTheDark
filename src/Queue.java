public class Queue<T>
{
    QNode<T> Front;
    QNode<T> Rear;
    int size;

    Queue()
    {
        Front =null;
        Rear = null;
        size=0;
    }

    public void add(QNode<T> New)
    {
        if(size==0)
        {
            Rear=New;
            Front=New;
        }
        else
        {
            New.next = Rear;
            New.next.prev = New;
            Rear = New;
        }
        size++;
    }

    public QNode<T> pop()
    {
        QNode<T> tmp = Front;
        size--;
        if(size == 0)
        {
            Front =null;
            Rear=null;
            return tmp;
        }
        Front.prev.next = null;
        Front = Front.prev;
        return tmp;
    }
}

class QNode<T>
{
    QNode<T> prev;
    QNode<T> next;
    private T value;

    QNode(T value)
    {
        this.prev = null;
        this.next = null;
        this.value = value;
    }

    public T getValue() {return value;}
}
