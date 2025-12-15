package controllers;

import models.Cell;
import models.Template;

public class AutoFill {

    private Template template;
    private Cell[][] cells;

    public AutoFill(Template template) {
        this.template = template;
        cells = new Cell[template.getHeight()][template.getWidth()];
        for (int i = 0; i < template.getHeight(); i++) {
            for (int j = 0; j < template.getWidth(); j++) {
                cells[i][j] = (Cell) template.getCell(i, j);
            }
        }
    }
    
    public void fillDiagonally(Template t) {
        t.getCell(0, 0).fill();
//        int m = cells.length, n = cells[0].length;
//        Cell[] result = new Cell[m * n];
//        int row = 0, col = 0;
//
//        for (int i = 0; i < m * n; i++) {
//            result[i] = cells[row][col];
//
//            if ((row + col) % 2 == 0) {
//                if (col == n - 1) row++;
//                else if (row == 0) col++;
//                else { row--; col++; }
//            } else {
//                if (row == m - 1) col++;
//                else if (col == 0) row++;
//                else { row++; col--; }
//            }
//        }
//
//        //return result;
////        for (Cell cell : result) {
////            //cell.fill();
////            template.getCell(cell)
////            System.out.println(cell.getNumber());
////            try {
////                Thread.sleep(10);
////            } catch (InterruptedException e) {
////                e.printStackTrace();
////            }
////        }
//
//        for (Cell cell : result) {
//            for (int i = 0; i < t.getHeight(); i++) {
//                for (int j = 0; j < t.getWidth(); j++) {
//
//                    if (cell.equals(t.getCell(i, j)))  {
//                        System.out.println("here");
//                        t.getCell(i, j).fill();
//                    }
//                }
//            }
//        }

    }
}
