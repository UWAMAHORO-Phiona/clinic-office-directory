
export default function CourseTable({ courses }) {
    return (
        <table style={{border: '1px solid white'}}>
            <thead>
                <tr>
                    <th>Code</th>
                    <th>Name</th>
                    <th>Hour</th>
                </tr>
            </thead>
            <tbody>
                {
                    courses.map(course => (
                        <tr key={course.code}>
                            <td>{course.code}</td>
                            <td>{course.name}</td>
                            <td>{course.hour}</td>
                        </tr>
                    ))
                }
            </tbody>
           </table>
    )
}