package com.iotnhom6.myrobotapp.Model;

import java.io.Serializable;

public class SonicValue implements Serializable {
    public int left;
    public int right;
    public int F; // Sửa front thành F để khớp với MainPresenter

    public SonicValue(int left, int right, int front) {
        this.left = left;
        this.right = right;
        this.F = front;
    }

    // Giữ lại các getter/setter cũ nếu cần
    public int getLeft() {
        return left;
    }

    public void setLeft(int left) {
        this.left = left;
    }

    public int getRight() {
        return right;
    }

    public void setRight(int right) {
        this.right = right;
    }

    public int getFront() {
        return F;
    }

    public void setFront(int front) {
        this.F = front;
    }
}
